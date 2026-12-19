package com.arcanaworld.client;

import com.arcanaworld.network.SpellVisualPayload;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.LinkedHashMap;
import java.util.UUID;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.Arm;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import static com.arcanaworld.network.SpellVisualPayload.*;

/** Small native materials keyed to accepted casts and confirmed spell events, never to local aim. */
final class NativeSpellMotifs {
    private static final Identifier ATLAS=Identifier.of("arcanaworld","textures/vfx/native/phase_motifs.png");
    private static final Vec3d UP=new Vec3d(0,1,0);
    private static final int WINDUP=0,CREST=1,ICE=2,BOLT=3;
    private static final int MAX_VISUALS=24;
    private static final LinkedHashMap<UUID,Beat> ACTIVE=new LinkedHashMap<>();
    private record Beat(SpellVisualPayload event,int tile,Vec3d from,Vec3d at,long born,long updated,long ends){}

    private NativeSpellMotifs(){}
    static void clear(){ACTIVE.clear();}

    static void accept(SpellVisualPayload p,long now){
        boolean main=p.cast().equals(p.instance());
        if(p.phase()==END){ACTIVE.remove(p.instance());return;}
        if(p.phase()==RELEASE||p.phase()==IMPACT||main&&p.phase()==TELEGRAPH&&p.direction().lengthSquared()<.001){
            var windup=ACTIVE.get(p.cast());
            if(windup!=null&&windup.tile==WINDUP)ACTIVE.remove(p.cast());
        }
        var before=ACTIVE.get(p.instance());
        if(p.phase()==UPDATE){
            if(before!=null&&before.tile==BOLT&&before.event.phase()==RELEASE&&now<before.ends)
                ACTIVE.put(p.instance(),new Beat(before.event,BOLT,before.at,p.origin(),before.born,now,before.ends));
            return;
        }
        if(p.duration()==0||before!=null&&before.event.phase()==p.phase())return;
        int tile=-1;
        if(main&&p.phase()==TELEGRAPH&&p.direction().lengthSquared()>=.001)tile=WINDUP;
        else{
            tile=switch(p.skill().getPath()){
                case "water_leviathan_maelstrom" -> main&&p.phase()==RELEASE?CREST:-1;
                case "ice_absolute_zero" -> !main&&p.phase()==RELEASE&&p.dimensions().x>2?ICE:-1;
                case "lightning_thunder_lance" -> main&&p.phase()==IMPACT||!main&&p.phase()==RELEASE?BOLT:-1;
                default -> -1;
            };
        }
        if(tile<0)return;
        if(before==null&&ACTIVE.size()>=MAX_VISUALS){
            UUID replace=ACTIVE.entrySet().stream().filter(e->e.getValue().tile==WINDUP)
                .map(java.util.Map.Entry::getKey).findFirst().orElse(null);
            if(replace==null)return;
            ACTIVE.remove(replace);
        }
        ACTIVE.put(p.instance(),new Beat(p,tile,p.origin(),p.origin(),now,now,now+p.duration()));
        if(tile==ICE)PresentationCapture.onIceShatter(p);
    }

    static void tick(MinecraftClient mc,long now){
        ACTIVE.values().removeIf(b->b.ends<=now);
        if(mc.player==null||mc.world==null)return;
        int remaining=low(mc)?2:6;
        for(var b:ACTIVE.values()){
            if(remaining==0)break;
            long age=now-b.born;
            var p=b.event;
            if(mc.player.squaredDistanceTo(b.at)>32*32)continue;
            // Water/Lightning already emit an impact burst in SpellPerformance; no duplicate.
            if(b.tile==ICE&&age==2||b.tile==BOLT&&p.phase()==RELEASE&&age%3==1){
                var at=b.at;
                int n=Math.min(remaining,b.tile==ICE?4:2);
                for(int i=0;i<n;i++){
                    double a=i*2.39996+age*.65;
                    double r=b.tile==ICE?.7+i*.31:.32;
                    double x=Math.cos(a),z=Math.sin(a);
                    mc.world.addParticle(b.tile==ICE?ParticleTypes.SNOWFLAKE:ParticleTypes.ELECTRIC_SPARK,
                        at.x+x*r,at.y+.15,at.z+z*r,x*.038,.028,z*.038);
                }
                remaining-=n;
            }
        }
    }

    static void render(WorldRenderContext ctx,long now){
        var mc=MinecraftClient.getInstance();
        if(ACTIVE.isEmpty()||ctx.matrixStack()==null||mc.world==null)return;
        var eye=ctx.camera().getPos();var matrix=ctx.matrixStack().peek().getPositionMatrix();
        float sub=ctx.tickCounter().getTickDelta(false);
        boolean lower=low(mc);
        RenderSystem.enableDepthTest();RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
        RenderSystem.setShaderTexture(0,ATLAS);
        try{
            var buffer=Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS,VertexFormats.POSITION_TEXTURE_COLOR);
            for(var b:ACTIVE.values()){
                var p=b.event;
                double age=now+sub-b.born,t=Math.clamp(age/(b.ends-b.born),0,1);
                int alpha=(int)(195*Math.min(1,(1-t)*3.8));
                if(b.tile==WINDUP){
                    var actor=mc.world.getPlayerByUuid(p.owner());
                    if(actor==null||actor.isSpectator())continue;
                    var f=actor.getRotationVec(sub);
                    var side=new Vec3d(-f.z,0,f.x).normalize();
                    if(side.lengthSquared()<.01)side=new Vec3d(1,0,0);
                    if(actor.getMainArm()==Arm.LEFT)side=side.negate();
                    var at=actor.getLerpedPos(sub).add(0,actor.getHeight()*.67,0)
                        .add(f.multiply(.74)).add(side.multiply(.34)).subtract(eye);
                    if(at.lengthSquared()>28*28)continue;
                    double size=.12+.10*Math.min(1,t*3);
                    face(buffer,matrix,at,side.multiply(size),UP.multiply(size),
                        WINDUP,SchoolTheme.fromSkill(p.skill().toString()).highlightRgb(),alpha/2);
                    continue;
                }
                var at=b.from.lerp(b.at,Math.clamp(now+sub-b.updated,0,1)).subtract(eye);
                if(at.lengthSquared()>44*44)continue;
                switch(b.tile){
                    case CREST->{
                        double r=Math.clamp(p.dimensions().x*.5,1,16),swell=Math.min(1,age*.22)*(1-t*.65);
                        for(int i=0;i<(lower?3:6);i++){
                            double angle=-age*.15+i*Math.TAU/(lower?3:6);
                            var radial=new Vec3d(Math.cos(angle),0,Math.sin(angle));
                            var tangent=new Vec3d(-radial.z,0,radial.x);
                            var crest=at.add(radial.multiply(r*(.49+.23*swell))).add(0,.24+swell*.92,0);
                            face(buffer,matrix,crest,tangent.multiply(.77+swell*.87),UP.multiply(.33+swell*.64),
                                CREST,i%2==0?0xc1efff:0x83dbef,alpha);
                        }
                    }
                    case ICE->{
                        double r=Math.clamp(p.dimensions().x*.5,1,16);
                        int count=lower?5:12;
                        for(int i=0;i<count;i++){
                            double angle=i*Math.TAU/count+(p.cast().getLeastSignificantBits()&31)*.195;
                            var radial=new Vec3d(Math.cos(angle),0,Math.sin(angle));
                            var tangent=new Vec3d(-radial.z,0,radial.x);
                            var shard=at.add(radial.multiply(r*(.22+.72*t))).add(0,1.6*Math.sin(t*Math.PI)-.56,0);
                            face(buffer,matrix,shard,tangent.multiply(.23+.15*(i%3)),
                                UP.add(radial.multiply(t*.65)).multiply(.49+.23*(i%3)),ICE,0xc7f5ff,alpha);
                        }
                    }
                    case BOLT->{
                        boolean land=p.phase()==IMPACT;
                        double height=land?.8+3.2*(1-t):1.6;
                        double width=land?.58+.47*t:.46;
                        double angle=land?(p.cast().getLeastSignificantBits()&31)*.195:0;
                        var right=new Vec3d(Math.cos(angle),0,Math.sin(angle)).multiply(width);
                        var center=at.add(0,height*.82,0);
                        face(buffer,matrix,center,right,UP.multiply(height),BOLT,0xffed9a,alpha);
                        if(!lower)face(buffer,matrix,center,new Vec3d(-right.z,0,right.x),UP.multiply(height),
                            BOLT,0xd5b8ff,alpha*2/3);
                    }
                    default->{}
                }
            }
            var mesh=buffer.endNullable();if(mesh!=null)BufferRenderer.drawWithGlobalProgram(mesh);
        }finally{
            RenderSystem.depthMask(true);RenderSystem.enableCull();RenderSystem.disableBlend();
        }
    }

    private static boolean low(MinecraftClient mc){
        int fps=mc.getCurrentFps();
        return ClientPreferences.vfxQuality()==ClientPreferences.VfxQuality.LOW||(fps>0&&fps<45);
    }

    private static void face(BufferBuilder b,Matrix4f m,Vec3d center,Vec3d across,Vec3d up,int tile,int tint,int opacity){
        double clearance=center.length()-Math.max(across.length(),up.length());
        if(clearance<.30||opacity<=0)return;
        int alpha=(int)(opacity*Math.min(1,clearance/.95));
        for(int i=0;i<4;i++){
            int x=i==1||i==2?1:0,y=i<2?1:0;
            var p=center.add(across.multiply(x*2-1)).add(up.multiply(1-y*2));
            float u=(tile*16+.5f+15*x)/64,v=(.5f+15*y)/16;
            b.vertex(m,(float)p.x,(float)p.y,(float)p.z).texture(u,v)
                .color(tint>>16&255,tint>>8&255,tint&255,alpha);
        }
    }
}
