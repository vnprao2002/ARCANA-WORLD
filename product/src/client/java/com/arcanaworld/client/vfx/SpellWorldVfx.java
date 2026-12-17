package com.arcanaworld.client.vfx;

import com.arcanaworld.network.SpellVisualPayload;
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
        SERPENT("fire_serpent_surge","fire_serpent",false), METEOR("fire_meteor_cataclysm","meteor",true), WALL("ice_glacial_wall","frost_wall",false),
        GRID("lightning_pylon_array","thunder_grid",false), DRAGON("blood_crimson_dragon","crimson_dragon",true),
        BLADES("metal_sword_storm","blade_storm",false), FIRE_HIT(null,"fire_impact",false);
        private static final Identifier RUNE_TEXTURE=Identifier.of("arcanaworld","textures/vfx/spells/fire_rune.png");
        private static final Identifier PILLAR_TEXTURE=Identifier.of("arcanaworld","textures/vfx/spells/flame_pillar.png");
        final Identifier skill,texture; final boolean ultimate;
        Art(String id,String sprite,boolean ultimate){
            skill=id==null?null:Identifier.of("arcanaworld",id);
            texture=Identifier.of("arcanaworld","textures/vfx/spells/"+sprite+".png");
            this.ultimate=ultimate;
        }
        static Art of(Identifier id){for(var art:values())if(id.equals(art.skill))return art;return null;}
        boolean fire(){return this==SPARK||this==VORTEX||this==SERPENT||this==METEOR;}
    }
    private record Effect(Art art,SpellVisualPayload payload,Vec3d previous,long started,long updated,long expiry){}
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
            tick++;particleBudget=client.getCurrentFps()<45?12:24;
            var world=client.world;
            var next=world==null?null:world.getRegistryKey().getValue();
            if(!Objects.equals(next,dimension)){clear();dimension=next;}
            ACTIVE.values().removeIf(e->e.expiry<=tick);
            ENDED.values().removeIf(end->end<=tick);
        });
        WorldRenderEvents.LAST.register(SpellWorldVfx::render);
    }
    private static void clear(){ACTIVE.clear();ENDED.clear();dimension=null;}
    private static void accept(MinecraftClient client,SpellVisualPayload p){
        if(client.world==null||!client.world.getRegistryKey().getValue().equals(p.dimension()))return;
        if(!Objects.equals(dimension,p.dimension())){clear();dimension=p.dimension();}
        var art=Art.of(p.skill());
        if(p.phase()==SpellVisualPayload.IMPACT&&!p.instance().equals(p.cast())){
            if(client.player!=null&&client.player.getUuid().equals(p.owner()))com.arcanaworld.client.ArcanaPresentation.confirmedSpellHit();
            if(art!=null)accents(client,art,p);
            if(art!=null&&art.fire()&&ACTIVE.size()<LIMIT&&!ENDED.containsKey(p.instance()))
                ACTIVE.putIfAbsent(p.instance(),new Effect(Art.FIRE_HIT,p,p.origin(),tick,tick,tick+7));
            if(art==Art.SPARK&&particleBudget>0){
                particleBudget--;
                var pos=p.origin();
                client.world.playSound(pos.x,pos.y,pos.z,com.arcanaworld.presentation.ArcanaSounds.SPARK_IMPACT,
                    net.minecraft.sound.SoundCategory.PLAYERS,.30f,1,false);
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
        if(p.phase()!=SpellVisualPayload.UPDATE&&prior!=null&&prior.payload.phase()==p.phase()){
            if(p.phase()!=SpellVisualPayload.TELEGRAPH)return;
        }
        if(prior==null&&ACTIVE.size()==LIMIT){
            if(p.phase()==SpellVisualPayload.TELEGRAPH){
                var decorative=ACTIVE.entrySet().stream().filter(e->e.getValue().payload.phase()!=SpellVisualPayload.TELEGRAPH).findFirst();
                if(decorative.isPresent())ACTIVE.remove(decorative.get().getKey());else return;
            }else return;
        }
        long start=prior!=null&&p.phase()==SpellVisualPayload.UPDATE?prior.started:tick;
        int ttl=art==Art.SPARK?7:p.phase()==SpellVisualPayload.IMPACT?Math.max(6,p.duration()):p.duration();
        var prev=prior!=null&&p.phase()==SpellVisualPayload.UPDATE?prior.payload.origin():p.origin();
        ACTIVE.put(p.instance(),new Effect(art,p,prev,start,tick,tick+Math.max(1,ttl)));
        if(p.phase()==SpellVisualPayload.RELEASE||p.phase()==SpellVisualPayload.IMPACT)accents(client,art,p);
        if(art==Art.SPARK&&p.phase()==SpellVisualPayload.RELEASE){
            var pos=p.origin();
            client.world.playSound(pos.x,pos.y,pos.z,com.arcanaworld.presentation.ArcanaSounds.SPARK_RELEASE,
                net.minecraft.sound.SoundCategory.PLAYERS,.60f,1,false);
        }
    }
    private static void accents(MinecraftClient client,Art art,SpellVisualPayload p){
        var world=client.world;if(world==null)return;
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
            fireOverlays(matrix,camera,now,low);
        }finally{RenderSystem.depthMask(true);RenderSystem.enableCull();RenderSystem.disableBlend();}
    }
    private static void draw(Effect e,BufferBuilder mesh,Matrix4f m,Vec3d camera,double now,boolean low){
        var p=e.payload;var at=e.previous.lerp(p.origin(),Math.clamp((now-e.updated)/2,0,1)).subtract(camera);
        var flat=new Vec3d(p.direction().x,0,p.direction().z).normalize();
        if(flat.lengthSquared()==0)flat=new Vec3d(0,0,1);
        var side=new Vec3d(-flat.z,0,flat.x);
        double age=Math.max(0,now-e.started), life=Math.max(1,e.expiry-e.started), phase=Math.clamp(age/life,0,1);
        int alpha=(int)(215*(1-Math.max(0,phase-.70)/.30));
        switch(e.art){
            case SPARK->{
                if(p.phase()==SpellVisualPayload.TELEGRAPH)return;
                double length=p.dimensions().z,width=p.dimensions().x*.5,height=p.dimensions().y*.5;
                double advance=length*Math.min(1,.14+phase*.86);
                var center=at.add(flat.multiply(advance));
                // Hot crescent and two layered afterimages, kept inside the release dimensions.
                plane(mesh,m,center,side.multiply(width),new Vec3d(0,height,0),alpha);
                if(!low&&advance>.30)plane(mesh,m,center.subtract(flat.multiply(.28)),
                    side.multiply(width*.86),new Vec3d(0,height*.86,0),alpha/2);
            }
            case FIRE_HIT->{
                double size=.22+phase*.36;
                for(int i=0;i<(low?1:2);i++){
                    var across=i==0?side:flat;
                    plane(mesh,m,at,across.multiply(size),new Vec3d(0,size,0),alpha);
                }
            }
            case VORTEX->{
                double radius=p.dimensions().x*.5;
                ring(mesh,m,at.add(0,.07,0),radius,.36,low?24:44,age*.09,Math.max(95,alpha));
                if(p.phase()==SpellVisualPayload.TELEGRAPH)return;
                int ribbons=low?3:6;
                for(int i=0;i<ribbons;i++){
                    double theta=age*.16+i*2*Math.PI/ribbons;
                    var radial=new Vec3d(Math.cos(theta),0,Math.sin(theta));
                    var tangent=new Vec3d(-radial.z,0,radial.x);
                    var node=at.add(radial.multiply(radius*(.48+.12*Math.cos(age*.15+i)))).add(0,.55+.25*Math.sin(theta),0);
                    plane(mesh,m,node,tangent.multiply(.66),new Vec3d(0,.38,0),alpha);
                }
            }
            case SERPENT->{
                if(p.phase()==SpellVisualPayload.TELEGRAPH)return;
                if(p.phase()==SpellVisualPayload.IMPACT){
                    ring(mesh,m,at.add(0,.14,0),p.dimensions().x*.5*Math.min(1,.36+age*.18),.36,low?20:40,age*.08,alpha);
                }else{
                    plane(mesh,m,at,side.multiply(.7),new Vec3d(0,.52,0),Math.max(165,alpha));
                    int segments=low?3:7;
                    for(int i=1;i<=segments;i++){
                        double taper=1-i/9.0;
                        var coil=at.subtract(flat.multiply(i*.43)).add(side.multiply(Math.sin(age*.55-i*.85)*.32));
                        plane(mesh,m,coil,side.multiply(taper*.63),new Vec3d(0,taper*.32,0),Math.max(0,alpha-i*15));
                    }
                }
            }
            case METEOR->{
                if(p.phase()==SpellVisualPayload.TELEGRAPH){
                    ring(mesh,m,at.add(0,.07,0),Math.max(.1,p.dimensions().x*.5),.22,low?24:48,0,Math.max(168,alpha));
                }else if(p.phase()==SpellVisualPayload.IMPACT){
                    if(age<9)ring(mesh,m,at.add(0,.1,0),Math.max(.4,p.dimensions().x*.5*Math.min(1,.15+age/8)),.5,low?20:40,0,(int)(230*(1-age/9)));
                }else{
                    double spin=age*.17;
                    for(int i=0;i<(low?2:4);i++){
                        var across=new Vec3d(Math.cos(spin+i*Math.PI/4),0,Math.sin(spin+i*Math.PI/4));
                        plane(mesh,m,at,across.multiply(2.1),new Vec3d(0,2.1,0),Math.max(alpha,170));
                        plane(mesh,m,at.add(0,1.65,0),across.multiply(.86),new Vec3d(0,1.1,0),90);
                    }
                }
            }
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
    private static void fireOverlays(Matrix4f m,Vec3d camera,double now,boolean low){
        RenderSystem.setShaderTexture(0,Art.RUNE_TEXTURE);
        var runes=Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS,VertexFormats.POSITION_TEXTURE_COLOR);
        for(var effect:ACTIVE.values()){
            var p=effect.payload;
            if(!effect.art.fire()||p.origin().squaredDistanceTo(camera)>64*64)continue;
            boolean startup=p.phase()==SpellVisualPayload.TELEGRAPH;
            if(!startup&&effect.art!=Art.VORTEX)continue;
            double radius=switch(effect.art){
                case SPARK,SERPENT->.34;
                case VORTEX,METEOR->Math.max(.15,p.dimensions().x*.5);
                default->0;
            };
            if(radius==0)continue;
            var at=p.origin().subtract(camera);
            if(effect.art==Art.SPARK||effect.art==Art.SERPENT)at=at.add(0,-.25,0);
            else at=at.add(0,.075,0);
            double theta=(effect.art==Art.METEOR?0:now-effect.started)*.042;
            var u=new Vec3d(Math.cos(theta)*radius,0,Math.sin(theta)*radius);
            var v=new Vec3d(-u.z,0,u.x);
            plane(runes,m,at,u,v,startup?210:165);
        }
        var runeMesh=runes.endNullable();if(runeMesh!=null)BufferRenderer.drawWithGlobalProgram(runeMesh);

        RenderSystem.setShaderTexture(0,Art.PILLAR_TEXTURE);
        var pillars=Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS,VertexFormats.POSITION_TEXTURE_COLOR);
        for(var effect:ACTIVE.values()){
            var p=effect.payload;
            if(p.origin().squaredDistanceTo(camera)>64*64)continue;
            boolean vortex=effect.art==Art.VORTEX&&p.phase()==SpellVisualPayload.RELEASE;
            boolean impact=(effect.art==Art.METEOR||effect.art==Art.SERPENT)&&p.phase()==SpellVisualPayload.IMPACT;
            if(!vortex&&!impact)continue;
            double age=now-effect.started;if(impact&&age>=13)continue;
            double radius=Math.max(.2,p.dimensions().x*.5), centerHeight=impact?(effect.art==Art.METEOR?2.25:1):.48;
            int count=low?3:7;
            for(int i=0;i<count;i++){
                double theta=i*2*Math.PI/count+(vortex?age*.028:0);
                var radial=new Vec3d(Math.cos(theta),0,Math.sin(theta));
                var tangent=new Vec3d(-radial.z,0,radial.x);
                double distance=vortex?radius*.77:radius*Math.min(.42,.05+age*.025);
                double flameHeight=centerHeight*(.68+.22*Math.sin(theta*3+age*.63));
                var center=p.origin().subtract(camera).add(radial.multiply(distance)).add(0,flameHeight,0);
                int alpha=impact?(int)(235*(1-age/13)):155;
                plane(pillars,m,center,tangent.multiply(vortex?.49:.66),new Vec3d(0,flameHeight,0),alpha);
                if(!low&&impact)plane(pillars,m,center,radial.multiply(.54),new Vec3d(0,flameHeight,0),alpha/2);
            }
        }
        var pillarMesh=pillars.endNullable();if(pillarMesh!=null)BufferRenderer.drawWithGlobalProgram(pillarMesh);
    }
    private static void ring(BufferBuilder b,Matrix4f m,Vec3d at,double radius,double thick,int steps,double twist,int alpha){
        double inner=Math.max(0,radius-thick);
        for(int i=0;i<steps;i++){
            double a=twist+i*Math.PI*2/steps,z=twist+(i+1)*Math.PI*2/steps;
            var x=new Vec3d(Math.cos(a),0,Math.sin(a));var y=new Vec3d(Math.cos(z),0,Math.sin(z));
            vertex(b,m,at.add(x.multiply(inner)),0,0,alpha);vertex(b,m,at.add(y.multiply(inner)),1,0,alpha);
            vertex(b,m,at.add(y.multiply(radius)),1,1,alpha);vertex(b,m,at.add(x.multiply(radius)),0,1,alpha);
        }
    }
    private static void plane(BufferBuilder b,Matrix4f m,Vec3d center,Vec3d u,Vec3d v,int alpha){
        vertex(b,m,center.subtract(u).subtract(v),0,1,alpha);vertex(b,m,center.add(u).subtract(v),1,1,alpha);
        vertex(b,m,center.add(u).add(v),1,0,alpha);vertex(b,m,center.subtract(u).add(v),0,0,alpha);
    }
    private static void vertex(BufferBuilder b,Matrix4f m,Vec3d p,float u,float v,int alpha){
        b.vertex(m,(float)p.x,(float)p.y,(float)p.z).texture(u,v).color(255,255,255,Math.clamp(alpha,0,255));
    }
}
