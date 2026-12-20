package com.arcanaworld.client.vfx;

import static com.arcanaworld.client.vfx.SpellMesh.*;
import com.arcanaworld.network.SpellVisualPayload;
import com.arcanaworld.presentation.ArcanaSounds;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.*;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/** Authored earth, wind and plant signatures. Geometry is fed by authoritative spell snapshots. */
final class TerrainSpellArt {
    private enum Art { PEBBLE, WALL, SPIKES, FRACTURE, RAZOR, DASH, TYPHOON, TEMPEST, THORN, ROOT, BRAMBLE, GROVE }
    private record Effect(Art art,SpellVisualPayload p,Vec3d previous,long start,long update,long expiry){}
    private static final int OCHRE=0xc18e57, SAND=0xe6c78c, STONE=0x625255;
    private static final int AIR=0xd3fbec, MINT=0x6ec8bd, SKY=0xbbdff0;
    private static final int LEAF=0x9cdb74, LIME=0xddeb93, BARK=0x675747, MOSS=0x47815d;
    private static final Map<UUID,Effect> LIVE=new LinkedHashMap<>();
    private static final Map<UUID,Long> ENDED=new LinkedHashMap<>(),SOUND=new LinkedHashMap<>();
    private TerrainSpellArt(){}
    static void clear(){LIVE.clear();ENDED.clear();SOUND.clear();}
    static void tick(long time){
        LIVE.values().removeIf(e->e.expiry<=time);ENDED.values().removeIf(t->t<=time);SOUND.values().removeIf(t->t<=time);
    }
    static void accept(MinecraftClient mc,SpellVisualPayload p,long time){
        if(!p.skill().getNamespace().equals("arcanaworld"))return;
        Art art=switch(p.skill().getPath()){
            case "earth_pebble_burst"->Art.PEBBLE;
            case "earth_bulwark_wall"->Art.WALL;
            case "earth_spike_line"->Art.SPIKES;
            case "earth_continental_fracture"->Art.FRACTURE;
            case "wind_razor_blade"->Art.RAZOR;
            case "wind_slipstream_dash"->Art.DASH;
            case "wind_typhoon_vortex"->Art.TYPHOON;
            case "wind_vacuum_tempest"->Art.TEMPEST;
            case "plant_thorn_dart"->Art.THORN;
            case "plant_grasping_roots"->Art.ROOT;
            case "plant_bramble_patch"->Art.BRAMBLE;
            case "plant_primeval_grove"->Art.GROVE;
            default->null;
        };
        if(art==null)return;
        var id=p.instance();var prior=LIVE.get(id);
        if(p.phase()==SpellVisualPayload.END){
            LIVE.remove(id);ENDED.put(id,time+200);
            if(ENDED.size()>160)ENDED.remove(ENDED.keySet().iterator().next());
            return;
        }
        boolean update=p.phase()==SpellVisualPayload.UPDATE;
        if(ENDED.containsKey(id)||(update&&prior==null))return;
        if(p.phase()==SpellVisualPayload.IMPACT
                &&art!=Art.PEBBLE&&art!=Art.RAZOR&&art!=Art.THORN)return;
        if(prior==null&&LIVE.size()>=53){
            var transientArt=LIVE.values().stream().filter(e->e.p.phase()==SpellVisualPayload.IMPACT
                ||e.art==Art.SPIKES||e.art==Art.TEMPEST&&!e.p.cast().equals(e.p.instance())).findFirst();
            if(transientArt.isPresent())LIVE.remove(transientArt.get().p.instance());else return;
        }
        if(prior!=null&&prior.p.phase()==p.phase()&&!update)return;
        LIVE.put(id,new Effect(art,p,update?prior.p.origin():p.origin(),update?prior.start:time,time,time+Math.max(1,p.duration())));
        if(p.phase()!=SpellVisualPayload.RELEASE||mc.world==null)return;
        if(art==Art.TEMPEST&&!p.cast().equals(p.instance()))return;
        if((art==Art.THORN||art==Art.GROVE)&&p.dimensions().z==0){
            // This packet exists only after a real HP increase. Bound the sound to one per cast.
            var healKey=new UUID(p.cast().getMostSignificantBits()^1L,p.cast().getLeastSignificantBits());
            if(SOUND.putIfAbsent(healKey,time+8)==null){
                var healAt=p.origin().add(p.direction().multiply(p.dimensions().y));
                mc.world.playSound(healAt.x,healAt.y,healAt.z,ArcanaSounds.LIFE_PLANT,net.minecraft.sound.SoundCategory.PLAYERS,.22f,1,false);
            }
            return;
        }
        int repeat=switch(art){case SPIKES->6;case WALL->12;case TYPHOON->14;case ROOT->10;default->7;};
        if(SOUND.putIfAbsent(p.cast(),time+repeat)!=null)return;
        var event=switch(art){
            case PEBBLE->ArcanaSounds.PEBBLE_EARTH;
            case WALL->ArcanaSounds.WALL_EARTH;
            case SPIKES->ArcanaSounds.SPIKES_EARTH;
            case FRACTURE->ArcanaSounds.FRACTURE_EARTH;
            case RAZOR->ArcanaSounds.RAZOR_WIND;
            case DASH->ArcanaSounds.DASH_WIND;
            case TYPHOON->ArcanaSounds.TYPHOON_WIND;
            case TEMPEST->ArcanaSounds.TEMPEST_WIND;
            case THORN->ArcanaSounds.DART_PLANT;
            case ROOT->ArcanaSounds.ROOT_PLANT;
            case BRAMBLE->ArcanaSounds.BRAMBLE_PLANT;
            case GROVE->ArcanaSounds.GROVE_PLANT;
        };
        var at=p.origin();
        mc.world.playSound(at.x,at.y,at.z,event,net.minecraft.sound.SoundCategory.PLAYERS,art==Art.SPIKES?.26f:.43f,1,false);
    }
    static void render(WorldRenderContext ctx,long tick){
        if(LIVE.isEmpty()||ctx.matrixStack()==null)return;
        var mc=MinecraftClient.getInstance();if(mc.world==null)return;
        var eye=ctx.camera().getPos();var mat=ctx.matrixStack().peek().getPositionMatrix();
        double now=tick+ctx.tickCounter().getTickDelta(false);
        boolean low=mc.getCurrentFps()<45||LIVE.size()>20;
        SpellMesh.quality(low);
        RenderSystem.enableDepthTest();RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();RenderSystem.disableCull();RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        try{
            var mesh=Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS,VertexFormats.POSITION_COLOR);
            for(var e:LIVE.values()){
                var p=e.p;if(p.origin().squaredDistanceTo(eye)>4096)continue;
                var interval=e.art==Art.DASH?1:e.art==Art.TYPHOON&&p.dimensions().z==0?4:2;
                var at=e.previous.lerp(p.origin(),Math.clamp((now-e.update)/interval,0,1)).subtract(eye);
                var f=p.direction().normalize();
                var flat=new Vec3d(f.x,0,f.z).normalize();if(flat.lengthSquared()<1e-8)flat=new Vec3d(0,0,1);
                if(f.lengthSquared()==0)f=flat;
                var side=new Vec3d(-flat.z,0,flat.x);
                double age=Math.max(0,now-e.start),u=Math.clamp(age/Math.max(1,e.expiry-e.start),0,1);
                boolean aim=p.phase()==SpellVisualPayload.TELEGRAPH,impact=p.phase()==SpellVisualPayload.IMPACT;
                var g=p.dimensions();double a=(aim?120:220)*Math.clamp((e.expiry-now)/2.5,0,1);
                SpellAccents.draw(mesh,mat,p,at,f,side,age,u,a,low);
                switch(e.art){
                    case PEBBLE->pebble(mesh,mat,at,f,side,age,u,a,aim,impact,low);
                    case WALL->masonry(mesh,mat,at,flat,side,g,aim,u,a,low);
                    case SPIKES->spikes(mesh,mat,at,flat,side,g,aim,u,a);
                    case FRACTURE->fracture(mesh,mat,at,Math.max(1,g.x*.5),aim,u,a,low);
                    case RAZOR->razor(mesh,mat,at,f,side,u,a,aim,impact,low);
                    case DASH->wake(mesh,mat,at,flat,side,age,a,aim);
                    case TYPHOON->typhoon(mesh,mat,at,(g.z==0?g.x*.5:.55),age,u,a,aim,low);
                    case TEMPEST->tempest(mesh,mat,at,Math.max(1,g.x*.5),!p.cast().equals(p.instance()),aim,u,a,low);
                    case THORN->thorn(mesh,mat,at,f,side,g,aim,impact,u,a);
                    case ROOT->roots(mesh,mat,at,side,g,aim,u,a,low);
                    case BRAMBLE->bramble(mesh,mat,at,flat,side,g,aim,u,a,low);
                    case GROVE->grove(mesh,mat,at,f,side,g,aim,u,a,low);
                }
            }
            var result=mesh.endNullable();if(result!=null)BufferRenderer.drawWithGlobalProgram(result);
        }finally{RenderSystem.depthMask(true);RenderSystem.enableCull();RenderSystem.disableBlend();}
    }
    private static void pebble(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d f,Vec3d side,double age,double t,double a,boolean aim,boolean impact,boolean low){
        if(impact){for(int i=0;i<(low?4:7);i++){
            double ang=i*2.399963;
            var rock=polar(at,ang,.15+.49*t,.42*t*(1-t)*4);
            chip(b,m,rock,side,f,.08*(1-.4*t),OCHRE,SAND,a*(1-t));
        }return;}
        var p=at.add(0,aim?.31+.13*t:0,0);
        var axis=side.multiply(Math.cos(age*.42)).add(0,Math.sin(age*.42),0);
        chip(b,m,p,axis,f,aim?.15:.36,STONE,SAND,a);
        if(!aim){
            for(int i=1;i<=(low?2:4);i++)chip(b,m,p.subtract(f.multiply(i*.29)).add(axis.multiply(.08*Math.sin(i+age))),
                side,f,.12/(i*.39+1),OCHRE,SAND,a*(1-i*.17));
        }
    }
    private static void masonry(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d f,Vec3d side,Vec3d g,boolean aim,double t,double a,boolean low){
        if(aim){
            var l=at.subtract(side.multiply(g.x*.5));var r=at.add(side.multiply(g.x*.5));
            beam(b,m,l.add(0,.075,0),r.add(0,.075,0),.035,OCHRE,a);
            if(!low)for(int i=0;i<5;i++){
                var n=l.lerp(r,i*.25);beam(b,m,n,n.subtract(f.multiply(.33)).add(0,.04,0),.026,SAND,a);
            }
        }else{
            var p=at.subtract(f.multiply(.53));
            double up=Math.min(.85,.29+t*2);
            var l=p.subtract(side.multiply(.44)).add(0,up,0);var r=p.add(side.multiply(.44)).add(0,up,0);
            beam(b,m,l,r,.046,SAND,a*(1-t));
            beam(b,m,l.add(0,-.13,0),l.add(side.multiply(.29)).add(0,-.25,0),.024,OCHRE,a*.78);
            beam(b,m,r.add(0,-.09,0),r.subtract(side.multiply(.36)).add(0,-.24,0),.021,OCHRE,a*.78);
        }
    }
    private static void spikes(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d f,Vec3d side,Vec3d g,boolean aim,double t,double a){
        if(aim){
            for(int i=1;i<=4;i++){
                var p=at.add(f.multiply(i*.41)).add(0,.11,0);
                beam(b,m,p.subtract(side.multiply(.12)),p.add(f.multiply(.24)).add(side.multiply(.12)),.026,OCHRE,a);
            }
            return;
        }
        double rise=Math.sin(Math.PI*Math.min(1,t)*.92);
        for(int i=-1;i<=1;i++){
            var p=at.add(side.multiply(i*g.x*.26)).add(f.multiply(.13*(1-Math.abs(i))));
            var tip=p.add(f.multiply(.18)).add(0,.19+rise*g.y*(i==0?.48:.30),0);
            kite(b,m,p.subtract(side.multiply(.19)),tip,p.add(side.multiply(.20)),p.subtract(f.multiply(.18)),STONE,a*.70);
            beam(b,m,p.add(side.multiply(.20)),tip,.038,SAND,a);
        }
    }
    private static void fracture(BufferBuilder b,Matrix4f m,Vec3d at,double r,boolean aim,double t,double a,boolean low){
        int wedges=low?6:10;
        for(int i=0;i<wedges;i++){
            double ang=i*Math.TAU/wedges;var outer=polar(at,ang,r,.07);var fork=polar(at,ang+.12,r*.69,.08);
            if(aim){beam(b,m,outer,polar(at,ang+.13,r,.11),.025,OCHRE,a);continue;}
            var core=polar(at,ang-.06,r*(.17+.21*t),.085);
            beam(b,m,core,fork,.045+.08*t,STONE,a*.71);
            beam(b,m,fork,outer,.041,SAND,a*(1-t));
            var plate=polar(at,ang+.29,r*.86,.09+.38*t*(1-t));
            kite(b,m,core,fork,outer,plate,OCHRE,a*.20*(1-t));
        }
    }
    private static void razor(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d f,Vec3d side,double t,double a,boolean aim,boolean impact,boolean low){
        int n=low?6:12;Vec3d last=null;
        for(int i=0;i<=n;i++){
            double u=i/(double)n*2-1,arch=Math.max(0,1-u*u);
            var p=at.add(side.multiply(u*(aim?.39:impact?.29+.51*t:.89))).add(f.multiply(.41*arch)).add(0,.11*u,0);
            if(last!=null&&(i<n||!impact)){
                beam(b,m,last,p,.032+.022*arch,AIR,a);
                if(!low&&!aim)beam(b,m,last.subtract(f.multiply(.11)),p.subtract(f.multiply(.11)),.018,SKY,a*.59);
            }
            last=p;
        }
    }
    private static void wake(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d flat,Vec3d side,double age,double a,boolean aim){
        for(int j:new int[]{-1,1}){
            var heel=at.add(side.multiply(j*.31)).add(0,.17,0);
            var knee=heel.subtract(flat.multiply(aim?.22:.68)).add(0,.24,0);
            var aft=knee.subtract(flat.multiply(aim?.20:.62+.15*Math.sin(age*.70))).add(side.multiply(j*.25));
            beam(b,m,heel,knee,.040,AIR,a);beam(b,m,knee,aft,.027,MINT,a*.73);
        }
    }
    private static void typhoon(BufferBuilder b,Matrix4f m,Vec3d pos,double r,double age,double t,double a,boolean aim,boolean low){
        int arms=low?2:3,steps=low?6:11;
        for(int arm=0;arm<arms;arm++){
            Vec3d last=null;double angle=arm*Math.TAU/arms+age*.26;
            for(int j=0;j<=steps;j++){
                double u=j/(double)steps;
                var point=polar(pos,angle+u*3.3,r*(.22+.72*u),-.19+u*(aim?.73:1.53));
                if(last!=null)beam(b,m,last,point,.023+.015*u,arm%2==0?AIR:MINT,a*(.41+.42*u));
                last=point;
            }
        }
    }
    private static void tempest(BufferBuilder b,Matrix4f m,Vec3d pos,double r,boolean pulse,boolean aim,double t,double a,boolean low){
        var at=pos.add(0,.09,0);
        for(int i=0;i<6;i++){
            double angle=i*Math.TAU/6;
            var from=polar(at,angle,r,.09);var end=polar(at,angle+Math.TAU/6,r,.09);
            if(pulse){
                double shrink=.08+.71*(1-t);
                var in=polar(at,angle+.17,r*shrink,.32+.15*(1-t));
                beam(b,m,from.lerp(end,.21).lerp(in,t*.55),in,.045,AIR,a*(1-t));
                if(!low)beam(b,m,from.lerp(end,.63).lerp(in,t*.57),in.add(0,.12,0),.024,MINT,a*(1-t));
            }else{
                beam(b,m,from,from.lerp(end,.87),aim?.035:.047,MINT,a*.81);
                beam(b,m,from,from.add(0,aim?.17:.36,0),.036,AIR,a);
            }
        }
    }
    private static void thorn(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d f,Vec3d side,Vec3d g,boolean aim,boolean impact,double t,double a){
        if(!aim&&!impact&&g.z==0){leaf(b,m,at.add(f.multiply(g.y*t)),f,side,.19,LIME,a*(1-t*.42));return;}
        if(impact){leaf(b,m,at.add(0,.31*t,0),f,side,.11,LEAF,a*(1-t));return;}
        var head=at.add(f.multiply(aim?.18:.39));var tail=at.subtract(f.multiply(.21));
        var inset=at.add(side.multiply(.12));
        kite(b,m,head,inset,tail,at.subtract(side.multiply(.10)),MOSS,a);
        beam(b,m,head,inset,.026,LIME,a);
        for(int i:new int[]{-1,1})beam(b,m,at,tail.add(side.multiply(i*.14)).add(0,.12,0),.035,BARK,a*.89);
    }
    private static void roots(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d side,Vec3d g,boolean aim,double t,double a,boolean low){
        boolean bound=g.z==0&&!aim;int strands=low?4:7;
        double radius=bound?Math.max(.21,g.x*.71):Math.max(.56,g.x*.47);
        for(int i=0;i<strands;i++){
            double n=i*Math.TAU/strands;
            var toe=polar(at,n,radius,.08);
            var knot=bound?polar(at,n+.58,radius*.54,Math.min(.62,g.y*.4)) : polar(at,n+.39,radius*.28,.08+.18*t);
            var fork=toe.lerp(knot,.40).add(side.multiply(i%2==0?.13:-.12));
            beam(b,m,toe,fork,.042,BARK,a);beam(b,m,fork,knot,.047,bound?BARK:MOSS,a);
            if(bound&&!low)beam(b,m,knot,knot.add(0,.10,0).add(side.multiply(.12)),.025,LEAF,a);
        }
    }
    private static void bramble(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d f,Vec3d side,Vec3d dim,boolean aim,double t,double a,boolean low){
        double w=dim.x*.5,z=dim.z*.5;int n=low?4:7;
        for(int i=0;i<=n;i++){
            double x=i*2.0/n-1;
            for(int s:new int[]{-1,1}){
                var root=at.add(side.multiply(w*x)).add(f.multiply(z*s)).add(0,.08,0);
                var next=at.add(side.multiply(w*s)).add(f.multiply(z*x)).add(0,.08,0);
                strand(b,m,root,f.multiply(-s),side,x,aim,t,a);
                strand(b,m,next,side.multiply(-s),f,x,aim,t,a);
            }
        }
    }
    private static void strand(BufferBuilder b,Matrix4f m,Vec3d root,Vec3d inward,Vec3d offset,double x,boolean aim,double t,double a){
        var elbow=root.add(inward.multiply(aim?.21:.50)).add(offset.multiply(x*.26)).add(0,.18,0);
        var point=elbow.add(inward.multiply(.25)).add(0,aim?.05:.39*(1-.4*t),0);
        beam(b,m,root,elbow,.033,MOSS,a*.80);beam(b,m,elbow,point,.030,BARK,a);
        if(!aim)beam(b,m,elbow,point.add(offset.multiply(.22)).add(0,-.18,0),.019,LEAF,a*.72);
    }
    private static void grove(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d f,Vec3d side,Vec3d g,boolean aim,double t,double a,boolean low){
        if(!aim&&g.z==0){leaf(b,m,at.add(f.multiply(t*g.y)),f,side,.31,LIME,a*(1-t*.50));return;}
        double r=Math.max(1,g.x*.5);int n=low?4:7;
        for(int i=0;i<n;i++){
            double angle=i*Math.TAU/n;
            var foot=polar(at,angle,r*(.43+.21*Math.sin(i*2.3)),.08);
            var root=polar(at,angle+.17,r,.10);
            var joint=foot.lerp(root,.46).add(0,.22,0);
            beam(b,m,root,joint,.071,BARK,a*.82);beam(b,m,joint,foot,.085,MOSS,a*.87);
            if(aim)continue;
            double grow=Math.min(1,t*7)*Math.min(1,(1-t)*6);
            // Camera-relative XZ only: a trunk by the caster should not blot out the target.
            double cameraFade=Math.clamp((Math.hypot(foot.x,foot.z)-1.6)/2.4,0,1);
            if(grow<=.02||cameraFade<=.01)continue;
            double scale=(i%3)*.13+.77;
            var left=polar(Vec3d.ZERO,angle+Math.PI/2,1,0);
            var forward=polar(Vec3d.ZERO,angle,1,0);
            groveTree(b,m,foot,left,forward,grow,scale,i%2==0?1:-1,a*cameraFade,low);
        }
    }
    private static void groveTree(BufferBuilder b,Matrix4f m,Vec3d foot,Vec3d side,Vec3d f,double grow,double scale,int sign,double a,boolean low){
        // Stair-step volumes are authored in tree-local units. Branches fork rather than stack cones.
        var bend=foot.add(side.multiply(.21*sign*scale));
        voxelBox(b,m,foot,side,f,.22*scale,0,1.22*grow,.20*scale,0x634332,a*.83);
        voxelBox(b,m,bend,side,f,.20*scale,.95*grow,2.18*grow,.18*scale,0x76523a,a*.88);
        var fork=bend.subtract(side.multiply(.39*sign*scale)).add(f.multiply(.22*scale));
        voxelBox(b,m,fork,side,f,.43*scale,1.45*grow,1.65*grow,.17*scale,0x685438,a*.84);
        voxelBox(b,m,fork,side,f,.55*scale,1.65*grow,2.22*grow,.46*scale,0x35604b,a*.72);
        voxelBox(b,m,bend.add(f.multiply(-.27*scale)),side,f,.64*scale,2.04*grow,2.69*grow,.52*scale,0x518346,a*.74);
        if(!low){
            voxelBox(b,m,bend.add(side.multiply(.31*sign*scale)).add(f.multiply(-.34*scale)),
                side,f,.40*scale,2.55*grow,2.91*grow,.36*scale,0x78aa60,a*.71);
            // A thin colored grain line, not a second translucent shell.
            var grain=bend.add(f.multiply(.184*scale));
            beam(b,m,grain.add(0,1.03*grow,0),grain.add(0,1.91*grow,0),.026,0xc9a76b,a*.67);
        }
    }
    private static void voxelBox(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d side,Vec3d f,double w,double bottom,double top,double d,int color,double a){
        var p=at.add(0,bottom,0);var l=p.subtract(side.multiply(w));var r=p.add(side.multiply(w));
        var a0=l.subtract(f.multiply(d));var a1=r.subtract(f.multiply(d));
        var a2=r.add(f.multiply(d));var a3=l.add(f.multiply(d));
        double h=top-bottom;
        var c0=a0.add(0,h,0);var c1=a1.add(0,h,0);var c2=a2.add(0,h,0);var c3=a3.add(0,h,0);
        kite(b,m,a0,a1,c1,c0,color,a);
        kite(b,m,a1,a2,c2,c1,SpellMesh.tint(color,.12),a);
        kite(b,m,a2,a3,c3,c2,color,a);
        kite(b,m,a3,a0,c0,c3,SpellMesh.tint(color,.12),a);
        kite(b,m,c0,c1,c2,c3,SpellMesh.tint(color,.23),a);
    }
    private static Vec3d polar(Vec3d center,double angle,double r,double y){return center.add(Math.cos(angle)*r,y,Math.sin(angle)*r);}
    private static void leaf(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d f,Vec3d side,double size,int color,double a){
        var tip=at.add(f.multiply(size)).add(0,size*.59,0);
        var stalk=at.subtract(f.multiply(size*.57));
        kite(b,m,stalk,at.subtract(side.multiply(size*.61)),tip,at.add(side.multiply(size*.61)),color,a);
        beam(b,m,stalk,tip,.023,LIME,a*.78);
    }
    private static void chip(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d side,Vec3d f,double size,int shade,int light,double a){
        var tip=at.add(f.multiply(size));var back=at.subtract(f.multiply(size*.66));var crown=at.add(0,size*.78,0);
        var l=at.subtract(side.multiply(size*.83));var r=at.add(side.multiply(size*.67));
        var base=at.add(0,-size*.37,0);
        kite(b,m,tip,l,back,crown,shade,a);kite(b,m,tip,crown,back,r,light,a*.86);
        kite(b,m,tip,r,back,base,shade,a*.68);kite(b,m,tip,base,back,l,shade,a*.74);
    }
}
