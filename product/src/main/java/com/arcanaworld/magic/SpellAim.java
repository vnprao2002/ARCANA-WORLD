package com.arcanaworld.magic;

import com.arcanaworld.combat.BossControlTarget;
import com.arcanaworld.combat.NoncombatServiceNpc;
import java.util.Comparator;
import java.util.Optional;
import java.util.function.IntBinaryOperator;
import java.util.stream.Stream;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.*;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

/** Canonical aim policy. Client calls are advisory; all admission and execution take place on the server. */
public final class SpellAim {
    public enum Mode { CASTER, DIRECTION, WALL, POINT, GROUND, ENTITY }
    public enum Status { READY, LIMIT, BLOCKED }
    public record Pick(Mode mode,Vec3d point,LivingEntity entity,Status status){
        public boolean valid(){return status!=Status.BLOCKED;}
    }
    public enum WallCellStatus {
        PLACEABLE, CONTACT_ONLY, BLOCKED;
        static WallCellStatus classify(boolean occupied,boolean canDamageOccupant){
            return !occupied?PLACEABLE:canDamageOccupant?CONTACT_ONLY:BLOCKED;
        }
    }
    public record WallCell(BlockPos pos,WallCellStatus status){}
    public record WallGuide(Vec3d point,java.util.List<WallCell> cells){
        public WallGuide{cells=java.util.List.copyOf(cells);}
        public Pick pick(){
            return new Pick(Mode.WALL,point,null,wallAdmission(cells.stream().map(WallCell::status)));
        }
    }
    static Status wallAdmission(Stream<WallCellStatus> cells){
        return cells.anyMatch(cell->cell!=WallCellStatus.BLOCKED)?Status.READY:Status.BLOCKED;
    }
    private record Ray(Vec3d from,Vec3d at,boolean block,boolean clipped){}
    private static final double EPS=1e-7;
    private static final double AIM_AGREEMENT=Math.cos(Math.toRadians(25));
    private SpellAim(){}

    public static Mode mode(String shape){
        return switch(shape){
            case "DOME","SELF_GROVE","SELF_HEAL","SELF_SHATTER","SELF_SPHERE"->Mode.CASTER;
            case "WALL"->Mode.WALL;
            case "SINGLE","SWAP","TETHER","PARADOX","EPIDEMIC","CHAIN"->Mode.ENTITY;
            case "SKYFALL","HEXAGON","ROOT_PATCH","PILLAR","ERUPTION_SPHERE","RECTANGLE_ZONE","GRID"->Mode.GROUND;
            case "SPHERE","CYLINDER","CONVERGENCE","BLADE_STORM","CLOUD","RAIN","CONSTELLATION_BURST",
                 "CLONE_SEQUENCE","ECLIPSE","RESONANCE_BURST","GRAVITY_FIELD","SINGULARITY","HORIZON","PORTAL_BARRAGE",
                 "TIME_FIELD","STASIS","TRAP","CLUSTER_NOVA","GENESIS"->Mode.POINT;
            case "BOX","CONE","SELF_CONE","DASH","BLINK","ERUPTION_LINE","RIFT_LINE","REALITY_CLEAVE","WAVE",
                 "DRAGON_RUSH","RAY","DELAYED_RAY","EMERGENCE","PROJECTILE","PROJECTILE_SEQUENCE","RAY_SEQUENCE",
                 "SERPENT","RECURSIVE_VORTEX","MORPHING_PROJECTILE","EXPLODING_PROJECTILE","ORGANIC_PROJECTILE",
                 "ERUPTION_PROJECTILE"->Mode.DIRECTION;
            default->throw new IllegalArgumentException("No aim policy for spell geometry "+shape);
        };
    }

    public static boolean angularAgreement(Vec3d nativeDirection,Vec3d presented){
        return validDirection(nativeDirection)&&validDirection(presented)
            &&nativeDirection.normalize().dotProduct(presented.normalize())>=AIM_AGREEMENT;
    }
    public static boolean validDirection(Vec3d direction){
        return direction!=null&&Double.isFinite(direction.lengthSquared())&&direction.lengthSquared()>1e-8;
    }
    public static boolean within(Vec3d start,Vec3d end,double range){
        return start!=null&&end!=null&&Double.isFinite(range)&&range>=0&&start.squaredDistanceTo(end)<=range*range+EPS;
    }
    public static Vec3d horizontal(PlayerEntity player,Vec3d direction){
        var result=new Vec3d(direction.x,0,direction.z);
        return result.lengthSquared()<1e-8?Vec3d.fromPolar(0,player.getYaw()):result.normalize();
    }

    public static Pick select(PlayerEntity player,SpellProgram program,Vec3d direction){
        var world=player.getWorld();
        var eye=player.getEyePos();
        var mode=mode(program.shape());
        if(mode==Mode.CASTER)return new Pick(mode,player.getBoundingBox().getCenter(),null,Status.READY);
        if(mode==Mode.WALL){
            var center=wallCenter(player,program,direction);
            return new Pick(mode,center==null?player.getPos().add(horizontal(player,direction).multiply(program.value("range"))):center,null,
                center==null?Status.BLOCKED:wallAdmission(wallCells(player,program,direction,center).stream()
                    .map(pos->wallCellStatus(player,program,pos))));
        }
        var ray=ray(player,eye,direction,program.value("range"));
        if(mode==Mode.DIRECTION)return new Pick(mode,ray.at,null,Status.READY); // A directional cast may legitimately miss.
        if(mode==Mode.ENTITY){
            var target=selectEntity(player,program,ray);
            boolean valid=target!=null&&entityPlacement(player,program,target);
            return new Pick(mode,target==null?ray.at:target.getBoundingBox().getCenter(),target,valid?Status.READY:Status.BLOCKED);
        }
        var point=ray.at;
        if(ray.clipped&&!ray.block)return new Pick(mode,point,null,Status.BLOCKED);
        if(mode==Mode.GROUND){
            // Sample the visible side of a wall face, never the opposite column.
            var sample=ray.block?point.subtract(direction.normalize().multiply(.0001)):point;
            var ground=ground(world,sample);
            if(ground==null)return new Pick(mode,point,null,Status.BLOCKED);
            point=ground;
        }
        if(!validPoint(player,program,point))return new Pick(mode,point,null,Status.BLOCKED);
        if(!clearTo(player,point.add(0,mode==Mode.GROUND?.025:0,0)))
            return new Pick(mode,point,null,Status.BLOCKED);
        return new Pick(mode,point,null,ray.block?Status.READY:Status.LIMIT);
    }

    public static boolean validPoint(PlayerEntity player,SpellProgram program,Vec3d point){
        if(!within(player.getEyePos(),point,program.value("range")))return false;
        var world=player.getWorld();
        var p=BlockPos.ofFloored(point);
        if(!loaded(world,p))return false;
        if(mode(program.shape())==Mode.GROUND){
            if(!loaded(world,p.down())||!world.getBlockState(p.down()).isSideSolidFullSquare(world,p.down(),Direction.UP))return false;
            var clearance=new Box(point.add(-.02,.02,-.02),point.add(.02,.1,.02));
            if(world.getBlockCollisions(player,clearance).iterator().hasNext())return false;
        }
        double fall=program.optional("fall_height",0);
        if(fall>0){
            var sky=point.add(0,fall,0);
            var base=point.add(0,.03,0);
            if(!loaded(world,BlockPos.ofFloored(sky))||world.raycast(new RaycastContext(sky,base,
                RaycastContext.ShapeType.COLLIDER,RaycastContext.FluidHandling.NONE,player)).getType()!=HitResult.Type.MISS)return false;
        }
        return true;
    }

    public static boolean lockedPointValid(PlayerEntity player,SpellProgram program,Vec3d point){
        return validPoint(player,program,point)&&clearTo(player,point.add(0,mode(program.shape())==Mode.GROUND?.025:0,0));
    }

    private static boolean clearTo(PlayerEntity player,Vec3d point){
        var eye=player.getEyePos();var d=point.subtract(eye);
        if(d.lengthSquared()<EPS)return true;
        var trace=ray(player,eye,d,d.length());
        return (!trace.block&&!trace.clipped)||trace.at.squaredDistanceTo(point)<.0025;
    }

    private static LivingEntity selectEntity(PlayerEntity player,SpellProgram program,Ray ray){
        if(ray.from.squaredDistanceTo(ray.at)<EPS)return null;
        double margin=program.shape().equals("SWAP")?.125:.25;
        return player.getWorld().getEntitiesByClass(LivingEntity.class,new Box(ray.from,ray.at).expand(margin),e->eligible(player,program,e))
            .stream().flatMap(e->{
                var box=e.getBoundingBox().expand(margin);
                var hit=box.contains(ray.from)?Optional.of(ray.from):box.raycast(ray.from,ray.at);
                return hit.stream().map(v->new Contact(e,ray.from.squaredDistanceTo(v)));
            }).min(Comparator.comparingDouble(Contact::distance).thenComparing(c->c.target.getUuid())).map(Contact::target).orElse(null);
    }
    private record Contact(LivingEntity target,double distance){}

    public static boolean entityPlacement(PlayerEntity player,SpellProgram program,LivingEntity target){
        if(target==null||!eligible(player,program,target)||!player.canSee(target)
            ||target.getBoundingBox().squaredMagnitude(player.getEyePos())>Math.pow(program.value("range"),2)+EPS)return false;
        if(program.shape().equals("SWAP"))return spaceFor(player,target.getPos(),target)&&spaceFor(target,player.getPos(),player);
        return true;
    }

    private static boolean eligible(PlayerEntity player,SpellProgram program,LivingEntity target){
        if(target==player||!target.isAlive()||target.isRemoved()||target.isSpectator()||target.getWorld()!=player.getWorld()
            ||target.isInvulnerable()||target.isTeammate(player)||!NoncombatServiceNpc.canTarget(target))return false;
        if(program.shape().equals("SWAP")&&(target instanceof BossControlTarget||target.hasVehicle()||target.hasPassengers()||player.hasVehicle()||player.hasPassengers()))return false;
        if(target instanceof net.minecraft.entity.passive.TameableEntity pet&&player.getUuid().equals(pet.getOwnerUuid()))return false;
        // Preview may not know all server team/PVP checks. The server always uses the combat policy, too.
        if(player instanceof ServerPlayerEntity server&&target instanceof ServerPlayerEntity victim&&!server.shouldDamagePlayer(victim))return false;
        return true;
    }

    private static boolean spaceFor(LivingEntity entity,Vec3d at,LivingEntity counterpart){
        var world=entity.getWorld();
        var box=entity.getBoundingBox().offset(at.subtract(entity.getPos())).contract(.00001);
        int minX=MathHelper.floor(box.minX)>>4,maxX=MathHelper.floor(box.maxX)>>4;
        int minZ=MathHelper.floor(box.minZ)>>4,maxZ=MathHelper.floor(box.maxZ)>>4;
        if(!loaded(world,BlockPos.ofFloored(box.minX,box.minY,box.minZ))||!loaded(world,BlockPos.ofFloored(box.maxX,box.maxY,box.maxZ)))return false;
        for(int x=minX;x<=maxX;x++)for(int z=minZ;z<=maxZ;z++)
            if(!world.isChunkLoaded(new BlockPos(x<<4,MathHelper.floor(box.minY),z<<4)))return false;
        // The other participant is about to vacate this box. Terrain and bystanders still block it.
        return !world.getBlockCollisions(entity,box).iterator().hasNext()
            &&world.getOtherEntities(entity,box,actor->actor!=counterpart&&!actor.isSpectator()&&actor.isCollidable()).isEmpty();
    }

    public static Vec3d wallCenter(PlayerEntity player,SpellProgram program,Vec3d direction){
        var projected=player.getPos().add(horizontal(player,direction).multiply(program.value("range")));
        var center=ground(player.getWorld(),projected);
        return center!=null&&clearTo(player,center.add(0,.09,0))?center:null;
    }

    public static java.util.List<BlockPos> wallCells(PlayerEntity player,SpellProgram program,Vec3d direction,Vec3d center){
        var f=horizontal(player,direction);var side=new Vec3d(f.z,0,-f.x);
        var cells=new java.util.LinkedHashSet<BlockPos>();
        int width=program.ticks("width"),height=program.ticks("height");
        for(int x=0;x<width;x++)for(int y=0;y<height;y++)
            cells.add(BlockPos.ofFloored(center.add(side.multiply(x-(width-1)*.5))).up(y));
        return java.util.List.copyOf(cells);
    }

    /** Client-facing structural estimate. Claim hooks and the actual final write remain server-only. */
    public static WallGuide wallGuide(PlayerEntity player,SpellProgram program,Vec3d direction){
        var grounded=wallCenter(player,program,direction);
        var point=grounded==null?player.getPos().add(horizontal(player,direction).multiply(program.value("range"))):grounded;
        return new WallGuide(point,wallCells(player,program,direction,point).stream()
            .map(pos->new WallCell(pos,grounded==null?WallCellStatus.BLOCKED:wallCellStatus(player,program,pos))).toList());
    }

    static boolean wallCellOpen(PlayerEntity player,SpellProgram program,BlockPos pos){
        return wallCellStatus(player,program,pos)!=WallCellStatus.BLOCKED;
    }

    private static WallCellStatus wallCellStatus(PlayerEntity player,SpellProgram program,BlockPos pos){
        var world=player.getWorld();
        if(!loaded(world,pos)||!world.canPlayerModifyAt(player,pos)||!world.getBlockState(pos).isReplaceable()
            ||world.getBlockEntity(pos)!=null)return WallCellStatus.BLOCKED;
        var eye=player.getEyePos();
        var toward=Vec3d.ofCenter(pos).subtract(eye);
        if(toward.lengthSquared()>EPS){
            var trace=ray(player,eye,toward,toward.length());
            if(trace.block||trace.clipped)return WallCellStatus.BLOCKED;
        }
        var occupied=world.getEntitiesByClass(LivingEntity.class,new Box(pos),LivingEntity::isAlive);
        return WallCellStatus.classify(!occupied.isEmpty(),program.value("damage")>0
            &&occupied.stream().anyMatch(e->eligible(player,program,e)));
    }

    private static Vec3d ground(World world,Vec3d point){
        var p=BlockPos.ofFloored(point);
        for(int i=0;i<6;i++){
            var floor=p.down(i);var base=floor.up();
            if(!loaded(world,floor)||!loaded(world,base))return null;
            if(world.getBlockState(floor).isSideSolidFullSquare(world,floor,Direction.UP))return Vec3d.ofBottomCenter(base);
        }
        return null;
    }

    private static boolean loaded(World world,BlockPos p){
        return world.isInBuildLimit(p)&&world.getWorldBorder().contains(p)&&world.isChunkLoaded(p);
    }

    public static Vec3d blockSight(PlayerEntity player,Vec3d origin,Vec3d direction,double range){
        return ray(player,origin,direction,range).at;
    }

    private static Ray ray(PlayerEntity player,Vec3d origin,Vec3d direction,double range){
        if(!validDirection(direction)||!Double.isFinite(range)||range<=0)return new Ray(origin,origin,false,true);
        var world=player.getWorld();
        var requested=origin.add(direction.normalize().multiply(range));
        double reach=loadedFraction(origin,requested,(x,z)->world.isChunkLoaded(new BlockPos(x<<4,MathHelper.floor(origin.y),z<<4))?1:0);
        if(reach<=0)return new Ray(origin,origin,false,true);
        var end=origin.lerp(requested,reach);
        var hit=world.raycast(new RaycastContext(origin,end,RaycastContext.ShapeType.COLLIDER,RaycastContext.FluidHandling.NONE,player));
        boolean block=hit.getType()!=HitResult.Type.MISS;
        return new Ray(origin,block?hit.getPos():end,block,reach<1);
    }

    /** Exact chunk-grid walk; stop before the first unloaded column, even at a corner crossing. */
    static double loadedFraction(Vec3d a,Vec3d b,IntBinaryOperator loaded){
        int x=((int)Math.floor(a.x))>>4,z=((int)Math.floor(a.z))>>4;
        int ex=((int)Math.floor(b.x))>>4,ez=((int)Math.floor(b.z))>>4;
        if(loaded.applyAsInt(x,z)==0)return 0;
        double dx=b.x-a.x,dz=b.z-a.z;
        int stepX=dx>0?1:dx<0?-1:0,stepZ=dz>0?1:dz<0?-1:0;
        double nextX=stepX==0?Double.POSITIVE_INFINITY:(((x+(stepX>0?1:0))*16.0)-a.x)/dx;
        double nextZ=stepZ==0?Double.POSITIVE_INFINITY:(((z+(stepZ>0?1:0))*16.0)-a.z)/dz;
        double incX=stepX==0?Double.POSITIVE_INFINITY:16/Math.abs(dx);
        double incZ=stepZ==0?Double.POSITIVE_INFINITY:16/Math.abs(dz);
        while(x!=ex||z!=ez){
            double t=Math.min(nextX,nextZ);
            if(t>1)break;
            boolean moveX=nextX<=nextZ,moveZ=nextZ<=nextX;
            int nx=x+(moveX?stepX:0),nz=z+(moveZ?stepZ:0);
            if(loaded.applyAsInt(nx,nz)==0||moveX&&moveZ&&(loaded.applyAsInt(nx,z)==0||loaded.applyAsInt(x,nz)==0))
                return Math.max(0,t-EPS);
            x=nx;z=nz;
            if(moveX)nextX+=incX;
            if(moveZ)nextZ+=incZ;
        }
        return 1;
    }
}
