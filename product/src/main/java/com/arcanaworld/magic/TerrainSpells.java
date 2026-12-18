package com.arcanaworld.magic;

import com.arcanaworld.combat.*;
import com.arcanaworld.network.SpellVisualPayload;
import com.arcanaworld.player.ArcanaServer;
import java.util.*;
import net.minecraft.entity.*;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.*;
import net.minecraft.world.RaycastContext;

/** Terrain-aligned attacks and presentation tied to confirmed geometry/outcomes. */
final class TerrainSpells {
    private static final double DASH_STEP=.50;
    private static final Map<UUID,UUID> DASHING=new HashMap<>();
    static boolean isDashing(UUID player){return DASHING.containsKey(player);}
    private TerrainSpells(){}
    static boolean usesTerrainArt(MagicSchool school){
        return school==MagicSchool.EARTH||school==MagicSchool.WIND||school==MagicSchool.PLANT;
    }
    static boolean usesOwnRelease(SpellCast c){
        return switch(c.spec.school()){
            case EARTH->c.spec.slot()>=3;
            case WIND->c.spec.slot()==2||c.spec.slot()==3;
            case PLANT->c.spec.slot()>=2;
            default->false;
        };
    }
    static Vec3d windupPoint(SpellCast c){
        var feet=c.owner.getPos();
        return switch(c.spec.school()){
            case EARTH->switch(c.spec.slot()){
                case 1,3,4->feet;
                default->SpellShapes.ground(c,feet.add(SpellShapes.flat(c).multiply(c.program.value("range"))));
            };
            case WIND->c.spec.slot()==2?feet:c.spec.slot()==4?c.point:c.owner.getEyePos().add(SpellShapes.flat(c).multiply(.48)).add(0,-.17,0);
            case PLANT->switch(c.spec.slot()){
                case 2,3->SpellShapes.ground(c,c.point);
                case 4->feet;
                default->c.owner.getEyePos().add(SpellShapes.flat(c).multiply(.48)).add(0,-.18,0);
            };
            default->c.point;
        };
    }
    static boolean canAnchor(SpellCast c){return groundSample(c,c.owner.getPos().x,c.owner.getPos().z,c.owner.getY())!=null;}
    static void groundFlash(SpellCast c,Vec3d at,int duration,double marker){
        double r=c.program.optional("radius",1);
        // RELEASE denotes decorative secondary emission; only damage receipts use IMPACT.
        SpellVisuals.send(c,UUID.randomUUID(),SpellVisualPayload.RELEASE,at,c.direction,new Vec3d(2*r,marker,2*r),duration);
    }
    static void spikeLine(SpellCast c){
        var origin=c.owner.getPos();var facing=SpellShapes.flat(c);
        var previous=new Vec3d[]{groundSample(c,origin.x,origin.z,origin.y)}; if(previous[0]==null)return;
        double length=c.program.value("length"),width=c.program.value("width"),height=c.program.value("height");
        SpellTasks.add(c,SpellTasks.Kind.GENERAL,age->{
            var slice=TerrainMotion.earthSlice(age,length);
            if(!c.ownerPresent()||slice.length()==0)return false;
            var to=origin.add(facing.multiply(slice.end()));
            var next=groundSample(c,to.x,to.z,previous[0].y);
            if(next==null||Math.abs(next.y-previous[0].y)>1.001||blocked(c,previous[0],next))return false;
            var rear=previous[0];var midpoint=rear.lerp(next,.5).add(0,.66,0);
            var bounds=SpellShapes.volume(rear.add(0,height/2,0),facing,width,height,slice.length());
            SpellVisuals.send(c,UUID.randomUUID(),SpellVisualPayload.RELEASE,midpoint.subtract(0,.66,0),facing,new Vec3d(width,height,slice.length()),10);
            SpellCombat.hitMany(c,SkillTargets.oriented(c.world,bounds,c.program.targets(),
                entity->SpellCombat.valid(c,entity)&&SpellShapes.unobstructed(c,midpoint,entity)),c.program.value("damage"),0,false);
            previous[0]=next;
            return slice.end()<length;
        },natural->{});
    }
    static void slipstream(SpellCast c){
        var direction=SpellShapes.flat(c);double range=c.program.value("range");
        double width=c.program.value("width"),height=c.program.value("height");
        var live=new Vec3d[]{c.owner.getPos()};var id=UUID.randomUUID();var left=new double[]{range};var started=new boolean[]{false};
        DASHING.put(c.owner.getUuid(),id);
        SpellTasks.add(c,SpellTasks.Kind.GENERAL,age->{
            if(!id.equals(DASHING.get(c.owner.getUuid()))||age>Math.ceil(range/DASH_STEP)||!c.ownerPresent()||!ArcanaServer.storageAvailable(c.owner)
                    ||EntityCombatStatuses.hardControlled(c.owner)||EntityCombatStatuses.has(c.owner,StatusKey.ROOTED)
                    ||EntityCombatStatuses.has(c.owner,StatusKey.GROUNDED))return false;
            // A knockback/teleport during the dash cannot turn the intervening gap into hit area.
            var from=c.owner.getPos();
            if(started[0]&&from.squaredDistanceTo(live[0])>.75*.75)return false;
            var requested=direction.multiply(Math.min(DASH_STEP,left[0]));
            var planned=BlockPos.ofFloored(from.add(requested));
            if(!c.world.isChunkLoaded(planned)||!c.world.getWorldBorder().contains(planned))return false;
            c.owner.move(MovementType.SELF,requested);
            c.owner.velocityModified=true;
            var actual=c.owner.getPos().subtract(from);double distance=actual.horizontalLength();
            var result=TerrainMotion.dash(left[0],requested.length(),distance);
            if(!result.moved())return false;
            var forward=new Vec3d(actual.x,0,actual.z).normalize();
            live[0]=c.owner.getPos();left[0]=result.remaining();
            var dimension=new Vec3d(width,height,distance);
            // Anchor the leading trail to the position Minecraft collision actually reached.
            SpellVisuals.send(c,id,started[0]?SpellVisualPayload.UPDATE:SpellVisualPayload.RELEASE,live[0],forward,dimension,5);
            started[0]=true;
            var swept=SpellShapes.volume(from.add(0,height/2,0),forward,width,height,distance);
            SpellCombat.hitMany(c,SkillTargets.oriented(c.world,swept,c.program.targets(),e->SpellCombat.valid(c,e)
                &&SpellShapes.unobstructed(c,from.add(0,height*.55,0),e)),c.program.value("damage"),0,false);
            return result.continueAfterContact();
        },natural->{
            DASHING.remove(c.owner.getUuid(),id);
            if(started[0])SpellVisuals.send(c,id,SpellVisualPayload.END,live[0],direction,Vec3d.ZERO,0);
        });
    }
    static void splitTyphoon(SpellCast c,Vec3d center){
        var p=c.program;int count=p.ticks("children"),duration=p.ticks("duration");
        var inst=new UUID[count];var centers=new Vec3d[count];
        int[] tickSeen={-1};
        double childRadius=p.value("child_radius");
        var dim=new Vec3d(childRadius*2,2.45,0);
        for(int i=0;i<count;i++)inst[i]=UUID.randomUUID();
        SpellTasks.zone(c,duration,age->{
            boolean first=tickSeen[0]<0;
            for(int i=0;i<count;i++){
                var offset=TerrainMotion.child(i,count,age,duration,p.value("radius"));
                centers[i]=center.add(offset.x(),0,offset.z());
                if(first||age%4==0)SpellVisuals.send(c,inst[i],first?SpellVisualPayload.RELEASE:SpellVisualPayload.UPDATE,
                    centers[i],Vec3d.ZERO,dim,duration-age+1);
            }
            tickSeen[0]=age;
            if(age>0&&age%20==0){
                var union=new LinkedHashSet<LivingEntity>();
                for(var where:centers)union.addAll(SkillTargets.sphere(c.world,where,childRadius,p.targets(),e->SpellCombat.valid(c,e)));
                SpellCombat.hitMany(c,union.stream().limit(p.targets()).toList(),p.value("dps"),age/20,false);
            }
        },()->{
            if(tickSeen[0]>=0)for(int i=0;i<count;i++)
                SpellVisuals.send(c,inst[i],SpellVisualPayload.END,centers[i],Vec3d.ZERO,Vec3d.ZERO,0);
        });
    }
    static void rootBinding(SpellCast c,LivingEntity target){
        int remaining=rootTicks(c,target);
        if(remaining<=0)return;
        var id=UUID.randomUUID();var dim=new Vec3d(target.getWidth(),target.getHeight(),0);
        var last=new Vec3d[]{target.getPos()};
        SpellVisuals.send(c,id,SpellVisualPayload.RELEASE,last[0],Vec3d.ZERO,dim,remaining);
        SpellTasks.add(c,SpellTasks.Kind.GENERAL,age->{
            if(!target.isAlive()||target.getWorld()!=c.world)return false;
            int left=rootTicks(c,target);if(left<=0)return false;
            last[0]=target.getPos();
            if(age%3==0)SpellVisuals.send(c,id,SpellVisualPayload.UPDATE,last[0],Vec3d.ZERO,dim,left);
            return true;
        },natural->SpellVisuals.send(c,id,SpellVisualPayload.END,last[0],Vec3d.ZERO,Vec3d.ZERO,0));
    }
    static void healingLeaf(SpellCast c,Vec3d from,Vec3d to){
        var offset=to.subtract(from);
        SpellVisuals.send(c,UUID.randomUUID(),SpellVisualPayload.RELEASE,from,offset.normalize(),new Vec3d(.30,offset.length(),0),12);
    }
    private static int rootTicks(SpellCast c,LivingEntity target){
        long now=c.world.getServer().getOverworld().getTime();
        var fx=EntityCombatStatuses.ledger(target).get(StatusKey.ROOTED,now);
        return fx==null||!c.id.equals(fx.cast())||!EntityCombatStatuses.has(target,StatusKey.ROOTED)?0:(int)Math.min(200,fx.expiresAt()-now);
    }
    private static boolean blocked(SpellCast c,Vec3d a,Vec3d b){
        return c.world.raycast(new RaycastContext(a.add(0,1.10,0),b.add(0,1.10,0),RaycastContext.ShapeType.COLLIDER,
            RaycastContext.FluidHandling.NONE,c.owner)).getType()!=HitResult.Type.MISS;
    }
    private static Vec3d groundSample(SpellCast c,double x,double z,double y){
        var from=new Vec3d(x,y+1.075,z);
        var check=BlockPos.ofFloored(from);
        if(!c.world.isChunkLoaded(check)||!c.world.getWorldBorder().contains(check))return null;
        var hit=c.world.raycast(new RaycastContext(from,from.add(0,-2.15,0),RaycastContext.ShapeType.COLLIDER,
            RaycastContext.FluidHandling.NONE,c.owner));
        return hit.getType()==HitResult.Type.MISS?null:hit.getPos();
    }
}
