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

/** Ice: three asymmetric shards, actual placed blocks, convergence and two-beat shatter. */
final class FrostSpellArt {
    private enum Art { FLURRY,WALL,NOVA,ZERO }
    private record Effect(Art art,SpellVisualPayload p,Vec3d previous,long onset,long update,long end){}
    private static final int CLEAR=0xe5f8ff, FACET=0x7bd2ee, SHADE=0x598ec1;
    private static final int CAP=44, END_CAP=128;
    private static final Map<UUID,Effect> LIVE=new LinkedHashMap<>();
    private static final Map<UUID,Long> END=new LinkedHashMap<>();
    private static final Map<UUID,Long> WALL_SOUND=new LinkedHashMap<>();
    private FrostSpellArt(){}
    static void clear(){LIVE.clear();END.clear();WALL_SOUND.clear();}
    static void tick(long time){
        LIVE.values().removeIf(e->e.end<=time);END.values().removeIf(e->e<=time);WALL_SOUND.values().removeIf(e->e<=time);
    }
    static void accept(MinecraftClient client,SpellVisualPayload p,long time){
        if(!p.skill().getNamespace().equals("arcanaworld"))return;
        Art art=switch(p.skill().getPath()){
            case "ice_shard_flurry"->Art.FLURRY;
            case "ice_glacial_wall"->Art.WALL;
            case "ice_blizzard_nova"->Art.NOVA;
            case "ice_absolute_zero"->Art.ZERO;
            default->null;
        };
        if(art==null)return;
        var key=p.instance();
        var old=LIVE.get(key);
        if(p.phase()==SpellVisualPayload.END){
            LIVE.remove(key);END.put(key,time+180);
            if(END.size()>END_CAP)END.remove(END.keySet().iterator().next());
            return;
        }
        if(END.containsKey(key)||p.phase()==SpellVisualPayload.UPDATE&&old==null)return;
        if(p.phase()==SpellVisualPayload.IMPACT&&art!=Art.FLURRY)return;
        if(old!=null&&old.p.phase()==p.phase()&&p.phase()!=SpellVisualPayload.UPDATE)return;
        if(old==null&&LIVE.size()>=CAP)return;
        boolean update=p.phase()==SpellVisualPayload.UPDATE;
        LIVE.put(key,new Effect(art,p,update?old.p.origin():p.origin(),update?old.onset:time,time,time+p.duration()));
        if(p.phase()==SpellVisualPayload.RELEASE){
            if(art==Art.WALL&&WALL_SOUND.putIfAbsent(p.cast(),time+12)!=null)return;
            var sound=switch(art){
                case FLURRY->ArcanaSounds.FLURRY_ICE;
                case WALL->ArcanaSounds.WALL_ICE;
                case NOVA->ArcanaSounds.NOVA_ICE;
                case ZERO->!p.instance().equals(p.cast())?ArcanaSounds.SHATTER_ICE:ArcanaSounds.ZERO_ICE;
            };
            if(client.world!=null){var a=p.origin();client.world.playSound(a.x,a.y,a.z,sound,SoundCategory.PLAYERS,art==Art.FLURRY?.22f:.47f,1,false);}
        }
    }
    static void render(WorldRenderContext ctx,long tick){
        if(LIVE.isEmpty()||ctx.matrixStack()==null)return;
        var client=MinecraftClient.getInstance();if(client.world==null)return;
        var eye=ctx.camera().getPos();var m=ctx.matrixStack().peek().getPositionMatrix();
        double now=tick+ctx.tickCounter().getTickDelta(false);
        boolean low=client.getCurrentFps()<45||LIVE.size()>18;
        SpellMesh.quality(low);
        RenderSystem.enableDepthTest();RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();RenderSystem.disableCull();RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        try{
            var b=Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS,VertexFormats.POSITION_COLOR);
            for(var e:LIVE.values()){
                var p=e.p;if(p.origin().squaredDistanceTo(eye)>64*64)continue;
                double age=Math.max(0,now-e.onset),t=Math.clamp(age/Math.max(1,e.end-e.onset),0,1);
                boolean aim=p.phase()==SpellVisualPayload.TELEGRAPH,hit=p.phase()==SpellVisualPayload.IMPACT;
                double alpha=(aim?140:215)*Math.clamp((e.end-now)/2.3,0,1);
                var pos=e.previous.lerp(p.origin(),Math.clamp((now-e.update)/2,0,1)).subtract(eye);
                var f=p.direction().normalize();if(f.lengthSquared()==0)f=new Vec3d(0,0,1);
                var side=f.crossProduct(new Vec3d(0,1,0)).normalize();if(side.lengthSquared()==0)side=new Vec3d(1,0,0);
                SpellAccents.draw(b,m,p,pos,f,side,age,t,alpha,low);
                switch(e.art){
                    case FLURRY->{
                        if(hit)flakeHit(b,m,pos,t,alpha,low);
                        else crystal(b,m,pos,f,side,aim?.29:.55,aim?.073:.137,aim?1:(int)p.dimensions().y,
                            alpha*Math.clamp((pos.lengthSquared()-.25)/2.6,.22,1));
                    }
                    case WALL->{
                        // A child RELEASE is the receipt for this actual installed block.
                        if(p.phase()==SpellVisualPayload.RELEASE&&!p.instance().equals(p.cast()))
                            wallCell(b,m,pos,f,p.instance().getLeastSignificantBits(),age,alpha,low);
                    }
                    case NOVA->nova(b,m,pos,Math.max(.55,p.dimensions().x*.5),(int)p.dimensions().y,t,aim,alpha,low);
                    case ZERO->zero(b,m,pos.add(0,-.74,0),p.dimensions().x*.5,t,aim,!p.instance().equals(p.cast()),alpha,low);
                }
            }
            var built=b.endNullable();if(built!=null)BufferRenderer.drawWithGlobalProgram(built);
        }finally{RenderSystem.depthMask(true);RenderSystem.enableCull();RenderSystem.disableBlend();}
    }
    private static void flakeHit(BufferBuilder b,Matrix4f m,Vec3d p,double t,double a,boolean low){
        int n=low?3:5;
        for(int i=0;i<n;i++){
            double yaw=i*Math.TAU/n;
            var at=polar(p,yaw,.09+(.34+(i%3)*.075)*t,.05+.30*Math.sin(Math.PI*t));
            var f=new Vec3d(Math.cos(yaw),.35,Math.sin(yaw)).normalize();
            var s=new Vec3d(-Math.sin(yaw),0,Math.cos(yaw));
            crystal(b,m,at,f,s,.085+(i%3)*.035,.032,i%3+1,a*(1-t)*.86);
        }
    }
    private static void wallCell(BufferBuilder b,Matrix4f m,Vec3d p,Vec3d f,long seed,double age,double a,boolean low){
        // Choose a world-axis face so diagonal aim cannot decorate a neighbor cell.
        var x=Math.abs(f.x)>Math.abs(f.z)?new Vec3d(0,0,1):new Vec3d(1,0,0);
        var z=new Vec3d(-x.z,0,x.x);
        double veil=Math.clamp((p.lengthSquared()-.34)/3,.24,1);
        double variation=((seed&15)-7.5)/7.5; // stable per cell, independent of camera
        double h=.43+.47*Math.clamp(age/4.0,0,1);
        var foot=p.add(0,.035,0);
        var lo=foot.subtract(x.multiply(.40));
        var hi=foot.add(x.multiply(.40));
        var peak=foot.add(x.multiply(.13+.13*variation)).add(0,h,0);
        var back=foot.add(z.multiply(.23)).add(0,h*.48,0);
        var front=foot.subtract(z.multiply(.23)).add(0,h*.61,0);
        kite(b,m,lo,peak,front,lo,SHADE,a*.34*veil);
        kite(b,m,hi,back,peak,hi,FACET,a*.31*veil);
        beam(b,m,lo.add(0,h*.19,0),peak,.034,CLEAR,a*.82*veil);
        beam(b,m,peak,hi.add(0,h*.29,0),.022,FACET,a*.69*veil);
        if(!low){
            beam(b,m,foot.add(x.multiply(.08)).add(0,h*.14,0),front,.015,CLEAR,a*.68*veil);
            beam(b,m,back,foot.add(x.multiply(-.21)).add(0,h*.45,0),.016,FACET,a*.55*veil);
        }
    }
    private static void crystal(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d f,Vec3d side,double length,double width,int shape,double a){
        var up=side.crossProduct(f).normalize();
        var nose=at.add(f.multiply(length*(shape==1?1.10:.87)));
        var back=at.subtract(f.multiply(length*(shape==2?.36:.64))).add(up.multiply(shape==2?.07:-.035));
        var brow=at.add(f.multiply(length*.16)).add(up.multiply(width*(shape==3?1.19:.82)));
        var heel=at.subtract(f.multiply(length*.29)).add(up.multiply(width*.58));
        var edge=at.add(side.multiply(width*(shape==2?1.42:1)));
        var rim=at.subtract(side.multiply(width*(shape==3?1.26:1)));
        var under=at.subtract(up.multiply(width*.56));
        // Broken shard spine and faceted flanks instead of two coincident flat diamonds.
        kite(b,m,nose,edge,back,under,SHADE,a*.86);
        kite(b,m,nose,under,back,rim,0x3970a6,a*.73);
        kite(b,m,nose,brow,heel,edge,FACET,a);
        kite(b,m,nose,rim,heel,brow,CLEAR,a*.74);
        kite(b,m,edge,heel,back,back,SHADE,a*.93);
        kite(b,m,rim,back,heel,heel,FACET,a*.91);
        beam(b,m,nose,brow,.019,CLEAR,a);
        beam(b,m,heel,back,.013,CLEAR,a*.69);
    }
    private static void shatterShard(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d f,Vec3d side,double length,double width,int shape,double a){
        var up=side.crossProduct(f).normalize();
        var nose=at.add(f.multiply(length));
        var back=at.subtract(f.multiply(length*(shape==2?.28:.67))).add(up.multiply(shape==2?.12:-.035));
        var edge=at.add(side.multiply(width*(shape==2?1.55:1)));
        var rim=at.subtract(side.multiply(width));
        var ridge=at.add(up.multiply(width*.70));
        kite(b,m,nose,edge,back,ridge,FACET,a);
        kite(b,m,nose,ridge,back,rim,SHADE,a);
        beam(b,m,nose,ridge,.022,CLEAR,a);
        if(shape==3)beam(b,m,ridge,at.subtract(f.multiply(length*.46)).add(up.multiply(width*1.8)),.041,FACET,a);
    }
    private static void nova(BufferBuilder b,Matrix4f m,Vec3d pos,double radius,int authored,double t,boolean aim,double a,boolean low){
        int n=Math.clamp(authored,3,16);
        for(int i=0;i<n;i+=low?2:1){
            double theta=i*Math.TAU/n;
            double r=radius*(aim?(.66+.08*Math.sin(i)):(.08+.70*Math.min(1,Math.max(0,(t-.18)*1.34))));
            double y=(aim?.25:0)+.20*(i%3)+(aim?.32*t:.13*t);
            var at=polar(pos,theta,r,y);
            var inward=pos.subtract(at).normalize();if(inward.lengthSquared()==0)continue;
            var cross=new Vec3d(-Math.sin(theta),0,Math.cos(theta));
            if(aim){
                if(!low||i%3==0)crystal(b,m,at,inward,cross,.30,.095,i%3+1,a*.77);
            }else if(t>.12){
                double veil=Math.clamp((at.lengthSquared()-.35)/3,.20,1);
                beam(b,m,at,at.add(inward.multiply(.47)),.031,ICE_COLOR(i),a*(1-t));
                if(i%2==0)crystal(b,m,at,inward,cross,.16+.034*(i%3),.046,i%3+1,a*veil*(1-t));
            }
        }
    }
    private static int ICE_COLOR(int n){return n%3==0?CLEAR:FACET;}
    private static void zero(BufferBuilder b,Matrix4f m,Vec3d pos,double radius,double t,boolean aim,boolean hit,double a,boolean low){
        int n=low?12:23;
        for(int i=0;i<n;i++){
            double angle=i*Math.TAU/n;
            var rim=polar(pos,angle,radius,.08);
            if(aim){beam(b,m,rim,polar(pos,angle+.044,radius,.13),.031,FACET,a);continue;}
            // The rim stays fixed through the second pulse. Only fracture fragments move.
            var seam=polar(pos,angle+.079,radius*(.42+.21*(i%3)),.12);
            beam(b,m,rim,seam,hit?.037:.025,ICE_COLOR(i),a*(hit?.81*(1-t):.60));
            if(!hit){
                if(!low){
                    var fork=polar(pos,angle-.10,radius*(.37+.24*t),.11);
                    beam(b,m,seam,fork,.023,FACET,a*.61);
                    if(i%3==0){
                        var frost=seam.lerp(rim,.20);
                        double veil=Math.clamp((frost.lengthSquared()-.35)/3,.18,1);
                        beam(b,m,frost,polar(pos,angle+.017,radius*.93,.15),.016,CLEAR,a*.64*veil);
                    }
                }
                continue;
            }
            if(i%(low?3:2)!=0)continue;
            double wave=.33+.57*t;
            double jump=(.26+.16*(i%4))*Math.sin(Math.PI*t);
            var at=polar(pos,angle+.10,radius*wave,.14+jump);
            // Do not draw large flakes against the camera; hazard seams remain visible.
            double visible=Math.clamp((Math.hypot(at.x,at.z)-1.1)/2.0,0,1);
            if(visible<=.01)continue;
            var out=new Vec3d(Math.cos(angle),0,Math.sin(angle));
            var across=new Vec3d(-out.z,0,out.x);
            shatterShard(b,m,at,out,across,.12+.045*(i%4),.066,i%3+1,a*visible*(1-t)*.88);
        }
    }
    private static Vec3d polar(Vec3d pos,double angle,double radius,double y){
        return pos.add(Math.cos(angle)*radius,y,Math.sin(angle)*radius);
    }
}
