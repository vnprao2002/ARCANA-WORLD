package com.arcanaworld.client.vfx;

import com.arcanaworld.network.SpellVisualPayload;
import com.arcanaworld.presentation.ArcanaSounds;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.*;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.*;
import net.fabricmc.fabric.api.client.rendering.v1.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/** Original product VFX; visual snapshots never create damage, collision, or local Mana changes. */
public final class SpellWorldVfx {
    private enum Art {
        SPARK("fire_spark_slash","spark_slash",false), VORTEX("fire_thermal_vortex","thermal_vortex",false),
        SERPENT("fire_serpent_surge","fire_serpent",false), METEOR("fire_meteor_cataclysm","meteor",true), WALL(null,"frost_wall",false),
        GRID(null,"thunder_grid",false), DRAGON(null,"crimson_dragon",true),
        BLADES(null,"blade_storm",false), FIRE_HIT(null,"fire_impact",false);
        final Identifier skill,texture; final boolean ultimate;
        Art(String id,String sprite,boolean ultimate){
            skill=id==null?null:Identifier.of("arcanaworld",id);
            texture=Identifier.of("arcanaworld","textures/vfx/spells/"+sprite+".png");
            this.ultimate=ultimate;
        }
        static Art of(Identifier id){for(var art:values())if(id.equals(art.skill))return art;return null;}
        boolean fire(){return this==SPARK||this==VORTEX||this==SERPENT||this==METEOR;}
    }
    private record Effect(Art art,SpellVisualPayload payload,Vec3d previous,long started,long updated,long expiry,List<Vec3d> serpentPath){}
    private static final Map<UUID,Effect> ACTIVE=new LinkedHashMap<>();
    private static final Map<UUID,Long> ENDED=new LinkedHashMap<>();
    private static long tick;
    private static Identifier dimension;
    private static int particleBudget;
    private static final int LIMIT=40, ENDED_LIMIT=128;
    private SpellWorldVfx(){}
    public static void register(){
        ClientPlayNetworking.registerGlobalReceiver(SpellVisualPayload.ID,(p,context)->context.client().execute(()->accept(context.client(),p)));
        ClientPlayConnectionEvents.DISCONNECT.register((handler,client)->clear());
        ClientPlayConnectionEvents.JOIN.register((handler,sender,client)->clear());
        ClientTickEvents.END_CLIENT_TICK.register(client->{
            tick++;SpellPerformance.tick(tick);particleBudget=client.getCurrentFps()<45?12:24;
            var world=client.world;
            var next=world==null?null:world.getRegistryKey().getValue();
            if(!Objects.equals(next,dimension)){clear();dimension=next;}
            ACTIVE.values().removeIf(e->e.expiry<=tick);
            ENDED.values().removeIf(end->end<=tick);WaterSpellArt.tick(tick);FrostSpellArt.tick(tick);LightningSpellArt.tick(tick);TerrainSpellArt.tick(tick);AdvancedSkillArt.tick(tick);
        });
        WorldRenderEvents.LAST.register(ctx->{render(ctx);WaterSpellArt.render(ctx,tick);FrostSpellArt.render(ctx,tick);LightningSpellArt.render(ctx,tick);TerrainSpellArt.render(ctx,tick);AdvancedSkillArt.render(ctx,tick);});
    }
    private static void clear(){SpellPerformance.clear();ACTIVE.clear();ENDED.clear();WaterSpellArt.clear();FrostSpellArt.clear();LightningSpellArt.clear();TerrainSpellArt.clear();AdvancedSkillArt.clear();dimension=null;}
    private static void accept(MinecraftClient client,SpellVisualPayload p){
        if(client.world==null||!client.world.getRegistryKey().getValue().equals(p.dimension()))return;
        if(!Objects.equals(dimension,p.dimension())){clear();dimension=p.dimension();}
        SpellPerformance.accept(p,tick);
        com.arcanaworld.client.HybridVfxEngine.onVisualPacket(p);
        WaterSpellArt.accept(client,p,tick);FrostSpellArt.accept(client,p,tick);LightningSpellArt.accept(client,p,tick);TerrainSpellArt.accept(client,p,tick);AdvancedSkillArt.accept(client,p,tick);
        var art=Art.of(p.skill());
        if(p.phase()==SpellVisualPayload.IMPACT&&!p.instance().equals(p.cast())){
            if(client.player!=null&&client.player.getUuid().equals(p.owner()))com.arcanaworld.client.ArcanaPresentation.confirmedSpellHit();
            if(art!=null)accents(client,art,p);
            if(art==Art.SPARK&&particleBudget>0){
                particleBudget--;
                sound(client,p,ArcanaSounds.SPARK_IMPACT,.30f);
            }
            return;
        }
        if(art==null)return;
        if(p.phase()==SpellVisualPayload.END){
            ACTIVE.remove(p.instance());ENDED.put(p.instance(),tick+200);
            if(ENDED.size()>ENDED_LIMIT)ENDED.remove(ENDED.keySet().iterator().next());
            return;
        }
        if(ENDED.containsKey(p.instance()))return;
        var prior=ACTIVE.get(p.instance());
        if(p.phase()==SpellVisualPayload.UPDATE&&prior==null)return;
        if(p.phase()==SpellVisualPayload.IMPACT&&art!=Art.METEOR&&art!=Art.SERPENT)return;
        if(p.phase()!=SpellVisualPayload.UPDATE&&prior!=null&&prior.payload.phase()==p.phase()
                &&!(art==Art.METEOR&&p.phase()==SpellVisualPayload.TELEGRAPH
                    &&prior.payload.direction().lengthSquared()>0&&p.direction().lengthSquared()==0))return;
        if(prior==null&&ACTIVE.size()==LIMIT){
            if(p.phase()==SpellVisualPayload.TELEGRAPH){
                var decorative=ACTIVE.entrySet().stream().filter(e->e.getValue().payload.phase()!=SpellVisualPayload.TELEGRAPH).findFirst();
                if(decorative.isPresent())ACTIVE.remove(decorative.get().getKey());else return;
            }else return;
        }
        long start=prior!=null&&p.phase()==SpellVisualPayload.UPDATE?prior.started:tick;
        int ttl=art==Art.SPARK?9:p.phase()==SpellVisualPayload.IMPACT?Math.max(6,p.duration()):p.duration();
        var prev=prior!=null&&p.phase()==SpellVisualPayload.UPDATE?prior.payload.origin():p.origin();
        List<Vec3d> trail=List.of();
        if(art==Art.SERPENT&&p.phase()==SpellVisualPayload.RELEASE)trail=List.of(p.origin());
        if(art==Art.SERPENT&&p.phase()==SpellVisualPayload.UPDATE){
            var points=new ArrayList<>(prior.serpentPath);
            if(points.isEmpty()||points.getLast().squaredDistanceTo(p.origin())>3.4*3.4)points.clear();
            if(points.isEmpty()||points.getLast().squaredDistanceTo(p.origin())>.0004)points.add(p.origin());
            if(points.size()>8)points.removeFirst();
            trail=List.copyOf(points);
        }
        ACTIVE.put(p.instance(),new Effect(art,p,prev,start,tick,tick+Math.max(1,ttl),trail));
        if(p.phase()==SpellVisualPayload.RELEASE||p.phase()==SpellVisualPayload.IMPACT)accents(client,art,p);
        if(art==Art.SPARK&&p.phase()==SpellVisualPayload.RELEASE&&client.player!=null
                &&client.player.getUuid().equals(p.owner())&&Boolean.getBoolean("arcanaworld.integrationProbe"))
            com.arcanaworld.verification.ClientIntegrationProbe.released();
        if(art.fire())fireSound(client,art,p);
    }
    private static void fireSound(MinecraftClient client,Art art,SpellVisualPayload p){
        switch(p.phase()){
            case SpellVisualPayload.TELEGRAPH->{
                if(art==Art.SERPENT)sound(client,p,ArcanaSounds.SERPENT_GATHER,.45f);
                if(art==Art.METEOR&&p.direction().lengthSquared()>0)sound(client,p,ArcanaSounds.METEOR_GATHER,.55f);
            }
            case SpellVisualPayload.RELEASE->{
                switch(art){
                    case SPARK->sound(client,p,ArcanaSounds.SPARK_RELEASE,.62f);
                    case VORTEX->sound(client,p,ArcanaSounds.VORTEX_RELEASE,.52f);
                    case SERPENT->sound(client,p,ArcanaSounds.SERPENT_RELEASE,.57f);
                    case METEOR->sound(client,p,ArcanaSounds.METEOR_FALL,.63f);
                    default->{}
                }
            }
            case SpellVisualPayload.IMPACT->{
                if(art==Art.SERPENT)sound(client,p,ArcanaSounds.SERPENT_IMPACT,.58f);
                if(art==Art.METEOR)sound(client,p,ArcanaSounds.METEOR_IMPACT,.78f);
            }
            default->{}
        }
    }
    private static void sound(MinecraftClient client,SpellVisualPayload p,net.minecraft.sound.SoundEvent sound,float volume){
        var pos=p.origin();
        client.world.playSound(pos.x,pos.y,pos.z,sound,net.minecraft.sound.SoundCategory.PLAYERS,volume,1,false);
    }
    private static void accents(MinecraftClient client,Art art,SpellVisualPayload p){
        var world=client.world;if(world==null)return;
        // Fire remains legible with vanilla particles disabled: its silhouettes are mod meshes.
        if(art.fire()||art==Art.FIRE_HIT)return;
        var random=new Random(p.instance().getLeastSignificantBits());
        boolean throttled=client.getCurrentFps()<45||ACTIVE.values().stream().filter(e->e.art.ultimate).count()>4;
        int count=Math.min(particleBudget,throttled?3:6);particleBudget-=count;
        var type=switch(art){
            case SPARK,VORTEX,SERPENT,FIRE_HIT->ParticleTypes.FLAME;
            case METEOR->p.phase()==SpellVisualPayload.IMPACT?ParticleTypes.FLAME:ParticleTypes.SMOKE;
            case WALL->ParticleTypes.SNOWFLAKE;case GRID->ParticleTypes.ELECTRIC_SPARK;
            case DRAGON->ParticleTypes.CRIMSON_SPORE;case BLADES->ParticleTypes.CRIT;
        };
        var origin=p.origin();
        for(int i=0;i<count;i++){
            double angle=random.nextDouble()*Math.PI*2,dx=Math.cos(angle),dz=Math.sin(angle);
            world.addParticle(type,origin.x+dx*.45,origin.y+.18,origin.z+dz*.45,dx*.035,.02+random.nextDouble()*.065,dz*.035);
        }
    }
    private static void render(WorldRenderContext ctx){
        if(ACTIVE.isEmpty()||ctx.matrixStack()==null)return;
        var client=MinecraftClient.getInstance();if(client.world==null)return;
        var camera=ctx.camera().getPos();var matrix=ctx.matrixStack().peek().getPositionMatrix();
        double now=tick+ctx.tickCounter().getTickDelta(false);
        boolean low=client.getCurrentFps()<45||ACTIVE.values().stream().filter(e->e.art.ultimate).count()>4;
        SpellMesh.quality(low);
        RenderSystem.enableDepthTest();RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();RenderSystem.disableCull();RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
        try{
            for(var art:Art.values()){
                RenderSystem.setShaderTexture(0,art.texture);
                var mesh=Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS,VertexFormats.POSITION_TEXTURE_COLOR);
                for(var e:ACTIVE.values())if(e.art==art&&e.payload.origin().squaredDistanceTo(camera)<=64*64)
                    draw(e,mesh,matrix,camera,now,low);
                var built=mesh.endNullable();if(built!=null)BufferRenderer.drawWithGlobalProgram(built);
            }
            fireChoreography(matrix,camera,now,low);
        }finally{RenderSystem.depthMask(true);RenderSystem.enableCull();RenderSystem.disableBlend();}
    }
    private static void draw(Effect e,BufferBuilder mesh,Matrix4f m,Vec3d camera,double now,boolean low){
        var p=e.payload;var at=position(e,now).subtract(camera);
        var flat=new Vec3d(p.direction().x,0,p.direction().z).normalize();
        if(flat.lengthSquared()==0)flat=new Vec3d(0,0,1);
        var side=new Vec3d(-flat.z,0,flat.x);
        double age=Math.max(0,now-e.started), life=Math.max(1,e.expiry-e.started), phase=Math.clamp(age/life,0,1);
        int alpha=(int)(215*(1-Math.max(0,phase-.70)/.30));
        switch(e.art){
            case SPARK,VORTEX,SERPENT->{ /* Their silhouettes are procedural, not world-facing decals. */ }
            case FIRE_HIT->{
                double size=.22+phase*.36;
                // A confirmed target gets a restrained local glint, not a screen flash.
                for(int i=0;i<(low?1:2);i++){
                    var across=i==0?side:flat;
                    plane(mesh,m,at,across.multiply(size),new Vec3d(0,size,0),alpha);
                }
            }
            case METEOR->{ /* Its falling stone is an opaque, pixel-textured volume in HybridVfxEngine. */ }
            case WALL->{
                double width=Math.max(.25,p.dimensions().x*.5),height=Math.max(.25,p.dimensions().y);
                int facets=low?3:5;
                for(int i=0;i<facets;i++){
                    double x=-width+(i+.5)*width*2/facets, y=height*(.62+(i%3)*.06);
                    plane(mesh,m,at.add(side.multiply(x)).add(0,y*.5,0),side.multiply(width/facets),new Vec3d(0,y*.5,0),alpha);
                }
            }
            case GRID->{
                var floor=at.add(0,.065,0);double w=p.dimensions().x*.5,l=p.dimensions().z*.5;
                int density=low?2:4;
                for(int i=0;i<=density;i++){
                    double cross=(2.0*i/density-1);
                    plane(mesh,m,floor.add(side.multiply(w*cross)),flat.multiply(l),side.multiply(.07),Math.max(alpha,145));
                    plane(mesh,m,floor.add(flat.multiply(l*cross)),side.multiply(w),flat.multiply(.07),Math.max(alpha,145));
                }
                for(int s:new int[]{-1,1})for(int f:new int[]{-1,1}){
                    var corner=floor.add(side.multiply(w*s)).add(flat.multiply(l*f)).add(0,.5,0);
                    plane(mesh,m,corner,side.multiply(.24),new Vec3d(0,.5,0),alpha);
                }
            }
            case DRAGON->{
                double width=Math.max(.6,p.dimensions().x*.5);
                var head=at.add(0,.15,0);
                plane(mesh,m,head,side.multiply(width),new Vec3d(0,width*.42,0),alpha);
                for(int i=1;i<=(low?3:6);i++){
                    double shrink=1-i/8.0;
                    var body=head.subtract(flat.multiply(i*.65)).add(side.multiply(Math.sin(age*.65-i*.7)*width*.22));
                    plane(mesh,m,body,side.multiply(width*shrink),flat.multiply(.48),Math.max(0,alpha-i*22));
                }
            }
            case BLADES->{
                double radius=Math.max(.4,p.dimensions().x*.5);
                int count=low?3:6;
                for(int i=0;i<count;i++){
                    double theta=age*.26+i*2*Math.PI/count;
                    var radial=new Vec3d(Math.cos(theta),0,Math.sin(theta));
                    var tangent=new Vec3d(-radial.z,0,radial.x);
                    var blade=at.add(radial.multiply(radius*.76)).add(0,.65+.32*Math.sin(theta*2),0);
                    plane(mesh,m,blade,tangent.multiply(.82),new Vec3d(radial.x*.36,.43,radial.z*.36),alpha);
                }
            }
        }
    }
    private static Vec3d position(Effect e,double now){
        double interval=e.art==Art.METEOR?1:2;
        return e.previous.lerp(e.payload.origin(),Math.clamp((now-e.updated)/interval,0,1));
    }
    private static final int EMBER=0xf65318, FLAME=0xffaa38, CORE=0xffedb0;
    private static void fireChoreography(Matrix4f m,Vec3d camera,double now,boolean low){
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        var b=Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS,VertexFormats.POSITION_COLOR);
        for(var e:ACTIVE.values()){
            var p=e.payload;
            if(!e.art.fire()||p.origin().squaredDistanceTo(camera)>64*64)continue;
            var at=position(e,now).subtract(camera);
            var forward=p.direction().normalize();
            var flat=new Vec3d(forward.x,0,forward.z).normalize();
            if(flat.lengthSquared()==0)flat=new Vec3d(0,0,1);
            var side=new Vec3d(-flat.z,0,flat.x);
            double age=Math.max(0,now-e.started);
            double t=Math.clamp(age/Math.max(1,e.expiry-e.started),0,1);
            double radius=p.dimensions().x*.5;
            boolean startup=p.phase()==SpellVisualPayload.TELEGRAPH, impact=p.phase()==SpellVisualPayload.IMPACT;
            switch(e.art){
                case SPARK->sweep(b,m,at,flat,side,p.dimensions(),t,low);
                case VORTEX->vortex(b,m,at,radius,age,t,startup,low);
                case SERPENT->{
                    var up=forward.crossProduct(side).normalize();
                    if(startup){
                        // Off-center so the player can see the flame coil in first person.
                        var hand=at.add(forward.multiply(.94)).add(side.multiply(.28)).add(up.multiply(-.29));
                        int steps=low?7:12;
                        Vec3d last=null;
                        for(int i=0;i<=steps;i++){
                            double u=i/(double)steps,theta=age*.70+u*8.5;
                            double r=(.14+.21*t)*(.55+.45*u);
                            var point=hand.add(forward.multiply(u*.66-.22)).add(side.multiply(Math.cos(theta)*r)).add(up.multiply(Math.sin(theta)*r));
                            if(last!=null)filament(b,m,last,point,.045+.034*u,FLAME,190);
                            last=point;
                        }
                    }else if(impact){
                        // The hot knot is immediate; the outer surge follows the real second pulse.
                        shards(b,m,at,age,Math.min(1.8,radius),low?5:9,.85);
                        if(age>=2)shock(b,m,at,Math.max(.2,radius),age-2,8,low?12:24,FLAME);
                    }else{
                        double near=Math.clamp((at.length()-.82)/1.65,0,1);
                        if(near>.025)serpentHead(b,m,at,forward,side,up,age,near);
                        // Follow the last server pose samples; never draw a backward ray through a corner.
                        var from=at;
                        int next=(now-e.updated)<2?e.serpentPath.size()-2:e.serpentPath.size()-1;
                        int visible=0;
                        for(int j=next;j>=0&&visible<(low?4:7);j--){
                            var tail=e.serpentPath.get(j).subtract(camera);
                            double distance=from.distanceTo(tail);
                            if(distance>.02&&distance<=3.4){
                                double u=visible/7.0;
                                double fade=Math.clamp((Math.min(from.length(),tail.length())-.62)/1.5,0,1);
                                if(fade>.02){
                                    paired(b,m,from,tail,.155*(1-u)+.025,FLAME,(int)(228*fade*(1-.70*u)));
                                    if(!low)filament(b,m,from,tail,.033*(1-u)+.013,CORE,(int)(192*fade*(1-u)));
                                }
                                visible++;
                            }
                            from=tail;
                        }
                    }
                }
                case METEOR->{
                    if(startup){
                        boolean falling=p.direction().lengthSquared()==0;
                        // Thin segmented landing guides instead of a filled, opaque disk.
                        int markers=low?8:12;
                        for(int i=0;i<markers;i++){
                            double theta=i*Math.TAU/markers;
                            var rim=radial(at,theta,radius,.08);
                            var inside=radial(at,theta,radius-.46,.13);
                            filament(b,m,rim,inside,.055,FLAME,falling?200:105+(int)(t*85));
                        }
                        if(!falling&&t<.82){
                            // Widely spaced cinders converge above the chosen point, not beneath the player.
                            double height=8.5;
                            int count=low?8:16;
                            for(int i=0;i<count;i++){
                                double u=(i/(double)count+.79*t)%1;
                                double theta=i*2.399963+age*.033,r=radius*(.08+.66*(1-u));
                                var end=radial(at,theta,r,height*u+.30);
                                var from=radial(at,theta-.033,r+.48,height*u-.25);
                                paired(b,m,from,end,.07,EMBER,125+(int)(u*84));
                            }
                        }
                    }else if(impact){
                        shock(b,m,at,Math.max(.4,radius),age,11,low?18:36,FLAME);
                        if(age<19)shards(b,m,at,age,Math.min(6,radius),low?8:16,3.4);
                        // Bounded smolder stays at the real landing site until the damage area ends.
                        int count=low?6:12;
                        for(int i=0;i<count;i++){
                            double theta=i*2.399963,r=radius*(.17+.62*((i*.37)%1));
                            double rise=(age*.087+i*.31)%1;
                            var from=radial(at,theta,r,.08+rise*.85);
                            var to=from.add(.07, .27+rise*.29,.06);
                            filament(b,m,from,to,.046,EMBER,(int)(155*(1-rise)*Math.min(1,(1-t)*4)));
                        }
                    }else{
                        int count=low?5:10;
                        for(int i=0;i<count;i++){
                            double theta=i*2.399963+age*.12;
                            var a=radial(at,theta, .65+(i%3)*.18, .3+i*.13);
                            var z=radial(at,theta-.15, .32+(i%4)*.15, 2.9+(i%4)*.45);
                            paired(b,m,a,z,.16,EMBER,150);
                        }
                    }
                }
                default->{}
            }
        }
        var mesh=b.endNullable();if(mesh!=null)BufferRenderer.drawWithGlobalProgram(mesh);
    }
    private static void serpentHead(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d forward,Vec3d side,Vec3d up,double age,double fade){
        // Mirrored voxel facets form a head with a split snout and two swept horns.
        // All offsets are visual only; the projectile collider keeps its original center.
        double bite=.10+.07*Math.sin(age*.58);
        for(int sign=-1;sign<=1;sign+=2){
            var wing=side.multiply(sign);
            var rear=at.subtract(forward.multiply(.43)).add(wing.multiply(.11));
            var cheek=at.subtract(forward.multiply(.04)).add(wing.multiply(.39));
            var eye=at.add(forward.multiply(.10)).add(wing.multiply(.31)).add(up.multiply(.20));
            var brow=at.subtract(forward.multiply(.15)).add(wing.multiply(.21)).add(up.multiply(.36));
            var snout=at.add(forward.multiply(.55)).add(wing.multiply(.15)).add(up.multiply(bite));
            var jaw=at.add(forward.multiply(.44)).add(wing.multiply(.14)).add(up.multiply(-bite-.15));
            var chin=at.subtract(forward.multiply(.07)).add(wing.multiply(.27)).add(up.multiply(-.20));
            faceted(b,m,rear,brow,eye,cheek,EMBER,(int)(232*fade));
            faceted(b,m,brow,at.add(up.multiply(.28)),snout,eye,FLAME,(int)(245*fade));
            faceted(b,m,eye,snout,at.add(forward.multiply(.61)),cheek,FLAME,(int)(221*fade));
            faceted(b,m,cheek,chin,jaw,at.add(forward.multiply(.34)).add(up.multiply(-bite-.21)),EMBER,(int)(211*fade));
            paired(b,m,eye.subtract(forward.multiply(.12)),eye.add(forward.multiply(.10)).add(up.multiply(.07)),.038,CORE,(int)(248*fade));
            var horn=brow.subtract(forward.multiply(.34)).add(wing.multiply(.27)).add(up.multiply(.24));
            faceted(b,m,rear,brow,horn,horn,FLAME,(int)(214*fade));
        }
    }
    private static void faceted(BufferBuilder b,Matrix4f m,Vec3d a,Vec3d c,Vec3d d,Vec3d z,int color,int alpha){
        colored(b,m,a,color,(int)(alpha*.66));colored(b,m,c,SpellMesh.tint(color,.24),alpha);colored(b,m,d,color,alpha);colored(b,m,z,color,(int)(alpha*.78));
    }
    private static void sweep(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d flat,Vec3d side,Vec3d dims,double t,boolean low){
        if(t>.8)return;
        int count=low?4:7;double reach=Math.min(1,t*3.1+.25),fade=1-t/.8;
        for(int i=0;i<count;i++){
            double u=(i+.5)/count;if(u>reach)break;
            double arch=1-Math.abs(2*u-1);
            var from=at.add(side.multiply(dims.x*(u-.5))).add(flat.multiply(dims.z*(.23+.34*arch+.24*reach)))
                .add(0,dims.y*(u*.55-.27),0);
            var tip=from.add(side.multiply(dims.x/count*.83)).add(0,dims.y/count*.40,0);
            int a=(int)(222*fade*(.70+.30*arch));
            SpellMesh.kite(b,m,from,tip,tip.add(flat.multiply(.36)).add(0,-.1,0),
                from.add(flat.multiply(.18)).add(0,-.1,0),i%2==0?FLAME:EMBER,a);
            filament(b,m,from,tip,.024,CORE,a);
        }
    }
    private static void vortex(BufferBuilder b,Matrix4f m,Vec3d at,double radius,double age,double t,boolean startup,boolean low){
        if(radius<.35)return;
        int marks=low?8:12;double fade=Math.min(1,(1-t)*7);
        for(int i=0;i<marks;i++){
            double theta=i*Math.TAU/marks;
            filament(b,m,radial(at,theta,radius,.065),radial(at,theta,radius-.26,.07),
                .033,FLAME,(int)((startup?110:162)*fade));
        }
        for(int i=0;i<3;i++){
            double theta=i*Math.TAU/3+age*(startup?.06:.14);
            for(int j=0;j<(low?2:3);j++){
                double q=j*.22,a=theta-q*.91;
                filament(b,m,radial(at,a,radius*(.81-q),.10+q*.38),
                    radial(at,a-.19,radius*(.66-q),.18+q*.55),.037,EMBER,(int)((startup?94:175)*fade));
            }
            if(startup)continue;
            // Tapered, staggered flame crests curl inward, under player eye height and inside the rim.
            for(int j=0;j<(low?1:3);j++){
                double p=((age*.12+j*.29+i*.11)%1),angle=theta-p*.57;
                double r=radius*(.71-.39*p);
                var rear=radial(at,angle+.14,r+.09,.055);
                var ridge=radial(at,angle,r,.15+.31*Math.sin(p*Math.PI));
                var head=radial(at,angle-.21,Math.max(.2,r-.24),.10);
                double visible=Math.min(1,Math.hypot(ridge.x,ridge.z)/1.7);
                faceted(b,m,rear,ridge,head,head,EMBER,(int)(175*fade*visible));
                filament(b,m,ridge,head,.035,FLAME,(int)(207*fade*visible));
            }
        }
    }
    private static void shards(BufferBuilder b,Matrix4f m,Vec3d at,double age,double radius,int count,double height){
        double t=age/19;
        for(int i=0;i<count;i++){
            double theta=i*2.399963;
            double r=.08+radius*t*(.55+((i*.38)%1)*.45);
            double rise=.15+height*(1.3*t-t*t)*(.55+((i*.71)%1)*.65);
            var a=radial(at,theta,r,rise);
            var z=radial(at,theta,r+.18+radius*.10,rise+.23);
            paired(b,m,a,z,.09,EMBER,(int)(225*Math.max(0,1-t)));
        }
    }
    private static void shock(BufferBuilder b,Matrix4f m,Vec3d at,double radius,double age,double duration,int count,int color){
        if(age>=duration)return;
        double t=Math.clamp(age/duration,0,1),r=radius*(.15+.85*(1-(1-t)*(1-t)));
        for(int i=0;i<count;i++){
            var a=radial(at,i*Math.TAU/count,r,.12+.30*(1-t));
            var z=radial(at,(i+.74)*Math.TAU/count,r,.13+.29*(1-t));
            filament(b,m,a,z,.09*(1.2-t),color,(int)(218*(1-t)));
        }
    }
    private static Vec3d radial(Vec3d pos,double angle,double radius,double height){
        return pos.add(Math.cos(angle)*radius,height,Math.sin(angle)*radius);
    }
    private static void paired(BufferBuilder b,Matrix4f m,Vec3d a,Vec3d z,double width,int color,int alpha){
        filament(b,m,a,z,width,color,alpha);
        filament(b,m,a,z,width*.32,CORE,Math.min(255,alpha+21));
    }
    private static void filament(BufferBuilder b,Matrix4f m,Vec3d a,Vec3d z,double width,int color,int alpha){
        SpellMesh.beam(b,m,a,z,width,color,alpha);
    }

    private static void band(BufferBuilder b,Matrix4f m,Vec3d a,Vec3d z,Vec3d n,int color,int alpha){
        colored(b,m,a.subtract(n),color,alpha);colored(b,m,z.subtract(n),color,alpha);
        colored(b,m,z.add(n),color,alpha);colored(b,m,a.add(n),color,alpha);
    }
    private static void colored(BufferBuilder b,Matrix4f m,Vec3d p,int color,int alpha){
        b.vertex(m,(float)p.x,(float)p.y,(float)p.z).color(color>>16&255,color>>8&255,color&255,Math.clamp(alpha,0,255));
    }
    private static void plane(BufferBuilder b,Matrix4f m,Vec3d center,Vec3d u,Vec3d v,int alpha){
        vertex(b,m,center.subtract(u).subtract(v),0,1,alpha);vertex(b,m,center.add(u).subtract(v),1,1,alpha);
        vertex(b,m,center.add(u).add(v),1,0,alpha);vertex(b,m,center.subtract(u).add(v),0,0,alpha);
    }
    private static void vertex(BufferBuilder b,Matrix4f m,Vec3d p,float u,float v,int alpha){
        b.vertex(m,(float)p.x,(float)p.y,(float)p.z).texture(u,v).color(255,255,255,Math.clamp(alpha,0,255));
    }
}
