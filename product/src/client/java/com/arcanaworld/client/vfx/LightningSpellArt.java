package com.arcanaworld.client.vfx;

import static com.arcanaworld.client.vfx.SpellMesh.*;
import com.arcanaworld.network.SpellVisualPayload;
import com.arcanaworld.presentation.ArcanaSounds;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.*;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/** Lightning topology follows confirmed hit links, confirmed teleport and server skyfall. */
final class LightningSpellArt {
    private enum Art{ JOLT, STEP, PYLON, THUNDER }
    private record Effect(Art art,SpellVisualPayload p,Vec3d previous,long start,long update,long end){}
    private static final int CORE=0xfaf5b7, WIRE=0xebce61, EDGE=0x9987fa;
    private static final Map<UUID,Effect> LIVE=new LinkedHashMap<>();
    private static final Map<UUID,Long> ENDED=new LinkedHashMap<>();
    private LightningSpellArt(){}
    static void clear(){LIVE.clear();ENDED.clear();}
    static void tick(long tick){LIVE.values().removeIf(e->e.end<=tick);ENDED.values().removeIf(e->e<=tick);}
    static void accept(MinecraftClient client,SpellVisualPayload p,long tick){
        if(!p.skill().getNamespace().equals("arcanaworld"))return;
        var art=switch(p.skill().getPath()){
            case "lightning_jolt"->Art.JOLT;
            case "lightning_flash_step"->Art.STEP;
            case "lightning_pylon_array"->Art.PYLON;
            case "lightning_thunder_lance"->Art.THUNDER;
            default->null;
        };
        if(art==null)return;
        var id=p.instance();var prior=LIVE.get(id);
        if(p.phase()==SpellVisualPayload.END){
            LIVE.remove(id);ENDED.put(id,tick+200);
            if(ENDED.size()>120)ENDED.remove(ENDED.keySet().iterator().next());
            return;
        }
        boolean update=p.phase()==SpellVisualPayload.UPDATE;
        if(ENDED.containsKey(id)||(update&&prior==null)||(prior==null&&LIVE.size()>=30))return;
        if(p.phase()==SpellVisualPayload.IMPACT&&!(art==Art.THUNDER&&p.cast().equals(id)))return;
        boolean keepStart=update||(art==Art.THUNDER&&prior!=null&&prior.p.phase()==SpellVisualPayload.TELEGRAPH
            &&p.phase()==SpellVisualPayload.TELEGRAPH);
        LIVE.put(id,new Effect(art,p,update?prior.p.origin():p.origin(),keepStart?prior.start:tick,tick,tick+Math.max(1,p.duration())));
        if(p.phase()==SpellVisualPayload.RELEASE||p.phase()==SpellVisualPayload.IMPACT){
            var sound=switch(art){
                case JOLT->ArcanaSounds.JOLT_LTG;
                case STEP->ArcanaSounds.STEP_LTG;
                case PYLON->ArcanaSounds.PYLON_LTG;
                case THUNDER->p.phase()==SpellVisualPayload.IMPACT?ArcanaSounds.THUNDER_LTG:null;
            };
            if(sound!=null&&client.world!=null){
                var a=p.origin();
                float volume=art==Art.JOLT?(float)(.25+.8*p.dimensions().x):.49f;
                client.world.playSound(a.x,a.y,a.z,sound,SoundCategory.PLAYERS,volume,art==Art.JOLT?1+(float)(.10-p.dimensions().x):1,false);
            }
        }
    }
    static void render(WorldRenderContext ctx,long time){
        if(LIVE.isEmpty()||ctx.matrixStack()==null)return;
        var client=MinecraftClient.getInstance();var camera=ctx.camera().getPos();var m=ctx.matrixStack().peek().getPositionMatrix();
        double now=time+ctx.tickCounter().getTickDelta(false);
        boolean low=client.getCurrentFps()<45||LIVE.size()>13;
        SpellMesh.quality(low);
        RenderSystem.enableDepthTest();RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();RenderSystem.disableCull();RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        try{
            var b=Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS,VertexFormats.POSITION_COLOR);
            for(var e:LIVE.values()){
                var p=e.p;if(p.origin().squaredDistanceTo(camera)>4096)continue;
                var pos=e.previous.lerp(p.origin(),Math.clamp((now-e.update)/2,0,1)).subtract(camera);
                var d=p.direction().normalize();var flat=new Vec3d(d.x,0,d.z).normalize();if(flat.lengthSquared()==0)flat=new Vec3d(0,0,1);
                var side=new Vec3d(-flat.z,0,flat.x);
                double age=Math.max(0,now-e.start),t=Math.clamp(age/Math.max(1,e.end-e.start),0,1);
                boolean aim=p.phase()==SpellVisualPayload.TELEGRAPH,hit=p.phase()==SpellVisualPayload.IMPACT;
                double a=(aim?140:216)*Math.clamp((e.end-now)/2,0,1);
                SpellAccents.draw(b,m,p,pos,d,side,age,t,a,low);
                switch(e.art){
                    case JOLT->zig(b,m,pos,pos.add(d.multiply(aim?.30:p.dimensions().z)),side,aim?.026:p.dimensions().x,a,t,low);
                    case STEP->{
                        if(!aim){
                            step(b,m,pos,flat,side,-1,t,a);
                            step(b,m,pos.add(flat.multiply(p.dimensions().z)),flat,side,1,t,a);
                        }
                    }
                    case PYLON->grid(b,m,pos,flat,side,p.dimensions(),aim,age,a,low);
                    case THUNDER->{
                        double r=p.dimensions().x*.5;
                        if(aim||hit){
                            int n=low?8:16;
                            for(int i=0;i<n;i++){
                                double theta=i*Math.TAU/n,rr=r*(hit?(.16+.84*t):1);
                                var front=ring(pos,theta,rr,.18);
                                var end=ring(pos,theta+(hit?.13:.058),rr*(hit?.94:.89),.16);
                                beam(b,m,front,end,hit?.064:.037,hit?CORE:EDGE,a*(hit?1-t:.80));
                            }
                        }else{
                            var tip=pos.add(d.multiply(.77));
                            zig(b,m,pos.subtract(d.multiply(1.71)),tip,side,.175,a,t,low);
                            beam(b,m,pos,tip,.055,CORE,a);
                        }
                    }
                }
            }
            var out=b.endNullable();if(out!=null)BufferRenderer.drawWithGlobalProgram(out);
        }finally{RenderSystem.depthMask(true);RenderSystem.enableCull();RenderSystem.disableBlend();}
    }
    private static void zig(BufferBuilder b,Matrix4f m,Vec3d from,Vec3d z,Vec3d side,double width,double a,double t,boolean low){
        int steps=low?5:9;Vec3d last=from;
        for(int i=1;i<=steps;i++){
            double u=i/(double)steps;
            var at=from.lerp(z,u).add(side.multiply(i==steps?0:(i%2==0?-1:1)*width*(2+t))).add(0,i==steps?0:.09*Math.sin(i*2.4),0);
            beam(b,m,last,at,width*.72,EDGE,a*.62);beam(b,m,last,at,width*.27,CORE,a);last=at;
        }
    }
    private static void step(BufferBuilder b,Matrix4f m,Vec3d pos,Vec3d forward,Vec3d side,int sign,double t,double a){
        for(int j=-1;j<=1;j++){
            var start=pos.add(side.multiply(j*.24)).add(0,.24+t*.40,0);
            var elbow=start.add(forward.multiply(.28*sign)).add(0,.33-t*.12,0);
            var end=elbow.add(side.multiply(j*.13)).add(forward.multiply(-.11*sign)).add(0,.37,0);
            beam(b,m,start,elbow,.043,WIRE,a);beam(b,m,elbow,end,.026,CORE,a*.94);
        }
    }
    private static void grid(BufferBuilder b,Matrix4f m,Vec3d pos,Vec3d flat,Vec3d side,Vec3d dim,boolean aim,double age,double a,boolean low){
        var base=pos.add(0,.08,0);double w=dim.x/2,z=dim.z/2;
        int n=aim||low?2:4;
        for(int j=0;j<=n;j++){
            double s=j*2.0/n-1;var x=base.add(side.multiply(w*s));var q=base.add(flat.multiply(z*s));
            double glow=a*(.62+.30*Math.sin(age*.15+j*.89));
            beam(b,m,x.subtract(flat.multiply(z)),x.add(flat.multiply(z)),.026,EDGE,glow);
            beam(b,m,q.subtract(side.multiply(w)),q.add(side.multiply(w)),.031,WIRE,glow);
        }
        for(int i:new int[]{-1,1})for(int j:new int[]{-1,1}){
            var foot=base.add(side.multiply(i*w)).add(flat.multiply(j*z));
            beam(b,m,foot,foot.add(0,aim?.25:1.00,0),.074,CORE,a*.76);
        }
    }
    private static Vec3d ring(Vec3d a,double t,double r,double y){return a.add(Math.cos(t)*r,y,Math.sin(t)*r);}
}
