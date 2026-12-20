package com.arcanaworld.client.vfx;

import com.arcanaworld.client.ArcanaGrimoire;
import com.arcanaworld.magic.*;
import com.arcanaworld.network.SpellVisualPayload;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.*;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import org.joml.Matrix4f;
import static com.arcanaworld.network.SpellVisualPayload.*;

/** Animation, material and mesh share the same server event clock. No extra combat events. */
public final class SpellPerformance {
    private record Beat(SpellVisualPayload p,SpellSpec spec,long start,long end){}
    private static final Map<UUID,Beat> materials=new LinkedHashMap<>(),poses=new HashMap<>();
    private static final Map<String,SpellSpec> spells=new HashMap<>();
    private static final Identifier ATLAS=Identifier.of("arcanaworld","textures/vfx/element_motion.png");
    private static final Vec3d UP=new Vec3d(0,1,0);
    private static long tick;
    private static final Map<UUID,Long> bursts=new HashMap<>();
    private static int allowance;
    private static void burst(SpellVisualPayload p,SpellSpec spec,long now){
        if(spec.school()==MagicSchool.FIRE||allowance==0||bursts.size()>=128||bursts.containsKey(p.cast()))return;
        boolean strike=p.phase()==IMPACT;
        if(spec.school()==MagicSchool.POISON&&!strike)return;
        if(!strike&&!(spec.ultimate()&&p.phase()==RELEASE&&p.cast().equals(p.instance())
                &&spec.school()!=MagicSchool.FIRE&&spec.school()!=MagicSchool.LIGHTNING))return;
        var mc=MinecraftClient.getInstance();var at=p.origin();
        if(mc.world==null||mc.player==null||mc.player.squaredDistanceTo(at)>32*32)return;
        bursts.put(p.cast(),now+240);
        var type=switch(spec.school()){
            case FIRE->net.minecraft.particle.ParticleTypes.SMALL_FLAME;
            case WATER->net.minecraft.particle.ParticleTypes.SPLASH;
            case LIGHTNING,METAL->net.minecraft.particle.ParticleTypes.ELECTRIC_SPARK;
            case ICE->net.minecraft.particle.ParticleTypes.SNOWFLAKE;
            case EARTH,SHADOW,CHAOS->net.minecraft.particle.ParticleTypes.SMOKE;
            case WIND,SOUND->net.minecraft.particle.ParticleTypes.CLOUD;
            case PLANT,POISON->net.minecraft.particle.ParticleTypes.SPORE_BLOSSOM_AIR;
            case BLOOD->net.minecraft.particle.ParticleTypes.CRIMSON_SPORE;
            case LIGHT,CHRONO->net.minecraft.particle.ParticleTypes.END_ROD;
            case GRAVITY,SPATIAL->net.minecraft.particle.ParticleTypes.REVERSE_PORTAL;
        };
        int count=Math.min(allowance,spec.ultimate()?10:3);allowance-=count;
        for(int i=0;i<count;i++){
            double a=i*2.4,r=spec.ultimate()?.65+i*.11:.21;
            double x=Math.cos(a),z=Math.sin(a);
            mc.world.addParticle(type,at.x+x*r,at.y+.14,at.z+z*r,x*.056,.035+i*.009,z*.056);
        }
    }
    static void tick(long now){
        tick=now;
        bursts.values().removeIf(end->end<=now);
        allowance=MinecraftClient.getInstance().getCurrentFps()<45||materials.size()>4?5:16;
        materials.values().removeIf(b->b.end<=now);
        poses.values().removeIf(b->b.end<=now);
    }
    static void clear(){poses.clear();materials.clear();bursts.clear();}
    static void accept(SpellVisualPayload p,long now){
        if(spells.isEmpty()){
            var book=ArcanaGrimoire.catalog();if(book==null)return;
            for(var row:book.schools().values())for(var s:row.skills())spells.put(s.id(),s);
        }
        var spec=spells.get(p.skill().toString());
        if(spec==null)return;
        var pose=poses.get(p.owner());
        if(p.phase()==END){
            materials.remove(p.instance());
            if(p.instance().equals(p.cast())&&pose!=null&&pose.p.cast().equals(p.cast())&&pose.p.phase()==TELEGRAPH)poses.remove(p.owner());
            return;
        }
        if(p.dimensions().y<0)return;
        var prior=materials.get(p.instance());
        if(p.phase()==UPDATE){
            if(prior!=null)materials.put(p.instance(),new Beat(p,spec,prior.start,prior.end));
            return;
        }
        if(prior!=null&&prior.p.phase()==p.phase())return;
        burst(p,spec,now);
        boolean chant=p.phase()==TELEGRAPH;
        if((chant&&p.direction().lengthSquared()>.001||p.phase()==RELEASE)
                &&(pose==null||!pose.p.cast().equals(p.cast())||pose.p.phase()==TELEGRAPH&&!chant)){
            int life=chant?p.duration():spec.ultimate()?13:7;
            if(life>0&&poses.size()<64)poses.put(p.owner(),new Beat(p,spec,now,now+life));
        }
        if(materials.size()>=64&&prior==null)return;
        int ttl=chant?p.duration():p.phase()==IMPACT?Math.min(p.duration(),12):Math.min(p.duration(),spec.ultimate()?32:16);
        if(ttl>0)materials.put(p.instance(),new Beat(p,spec,now,now+ttl));
    }

    // Authored gestures in school/slot order. L lift, S sweep, P thrust, C cradle,
    // B brace, X cross, D dive, W wide invocation, H hammer, R reach.
    private static final String[] GESTURES={"SCPL","PCSW","PBHL","PDCR","PRBW","PDCL","PBCH","PSXH",
        "PCRW","PLCL","DRSX","SBCW","PXRD","BCLX","SDPX","PCRW","PXCL"};
    public static void animate(PlayerEntityModel<?> model,LivingEntity player,float age){
        var beat=poses.get(player.getUuid());
        if(beat==null||player.isUsingItem()||player.isSwimming()||player.isFallFlying()||player.isSleeping())return;
        boolean chant=beat.p.phase()==TELEGRAPH;
        float t=Math.clamp((tick-beat.start+MathHelper.fractionalPart(age))/(beat.end-beat.start),0f,1f);
        float power=chant?Math.min(1,t*3):1-Math.max(0,(t-.46f)/.54f);
        float sweep=chant?-t:Math.min(1,5*t-1);
        boolean left=player.getMainArm()==Arm.LEFT;
        var hand=left?model.leftArm:model.rightArm;
        var other=left?model.rightArm:model.leftArm;
        float sign=left?-1:1;
        float pitch=-1.55f,roll=0,yaw=0,off=-.48f,spread=.28f;
        switch(GESTURES[beat.spec.school().ordinal()].charAt(beat.spec.slot()-1)){
            case 'L'->{pitch=chant?-2.93f:-1.46f;off=pitch;spread=.43f;roll=.43f;}
            case 'S'->{yaw=1.23f*sweep;roll=-.8f*sweep;pitch=-1.56f-.43f*sweep;}
            case 'C'->{pitch=off=chant?-1.06f:-1.9f;roll=spread=chant?-.68f:.74f;}
            case 'B'->{pitch=off=-1.34f;roll=spread=-.32f;yaw=.34f;}
            case 'X'->{pitch=-1.83f;off=-1.39f;roll=spread=.94f*sweep;}
            case 'D'->{pitch=chant?-1.36f:.84f;off=.88f;spread=roll=.53f;}
            case 'W'->{pitch=off=-1.94f;roll=spread=chant?.27f:1.31f;}
            case 'H'->{pitch=off=-2.15f+1.04f*sweep;roll=spread=-.19f;}
            case 'R'->{pitch=-2.42f;off=-1.45f;roll=.55f;}
            default->{pitch=chant?-2.34f:-1.55f;yaw=chant?-.75f:.08f;}
        }
        hand.pitch=MathHelper.lerp(power,hand.pitch,pitch);
        hand.roll=MathHelper.lerp(power,hand.roll,sign*roll);
        hand.yaw=MathHelper.lerp(power,hand.yaw,sign*yaw);
        other.pitch=MathHelper.lerp(power,other.pitch,off);
        other.roll=MathHelper.lerp(power,other.roll,-sign*spread);
        model.leftSleeve.copyTransform(model.leftArm);model.rightSleeve.copyTransform(model.rightArm);
    }

    static void render(WorldRenderContext ctx,long now){
        if(materials.isEmpty()||ctx.matrixStack()==null)return;
        var camera=ctx.camera().getPos();var m=ctx.matrixStack().peek().getPositionMatrix();
        var mc=MinecraftClient.getInstance();
        boolean low=mc.getCurrentFps()<45||materials.size()>16;
        double clock=now+ctx.tickCounter().getTickDelta(false);
        RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();RenderSystem.disableCull();RenderSystem.depthMask(false);
        try{
            RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);RenderSystem.setShaderTexture(0,ATLAS);
            var b=Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS,VertexFormats.POSITION_TEXTURE_COLOR);
            for(var beat:materials.values()){
                var p=beat.p;var at=p.origin().subtract(camera);
                if(at.lengthSquared()>48*48)continue;
                var school=beat.spec.school();
                // Poison's native school renderer owns its shapes. Keep the cast pose and verified
                // particle beats, but don't put a second atlas billboard across its field.
                if(school==MagicSchool.POISON||school==MagicSchool.WIND||hasOwnAtlasReplacement(p.skill().getPath()))continue;
                int row=school.ordinal();
                double age=clock-beat.start,t=Math.clamp(age/(beat.end-beat.start),0,1);
                int frame=Math.floorMod((int)(age*.85),8);
                var f=p.direction().normalize();var side=f.crossProduct(UP).normalize();
                if(side.lengthSquared()<.01)side=new Vec3d(1,0,0);
                boolean ult=beat.spec.ultimate(),impact=p.phase()==IMPACT;
                if(p.phase()==TELEGRAPH){
                    if(p.direction().lengthSquared()<.001)continue;
                    var actor=mc.world.getPlayerByUuid(p.owner());if(actor==null)continue;
                    at=actor.getLerpedPos((float)(clock-now)).subtract(camera).add(0,1.27,0).add(f.multiply(.69));
                    double size=(ult?.62:.29)*(.45+.55*t);
                    if(at.lengthSquared()<1)size*=.4;
                    face(b,m,at,side.multiply(size),side.crossProduct(f).multiply(size),row,frame,150);
                    continue;
                }
                int alpha=(int)(213*Math.min(1,(1-t)*3));
                if(impact){
                    double size=.22+.56*Math.sin(t*Math.PI*.8);
                    if(ult&&p.instance().equals(p.cast()))size*=3;
                    var right=at.normalize().crossProduct(UP).normalize();
                    face(b,m,at,right.multiply(size),UP.multiply(size),row,frame,alpha);
                    if(!low&&p.instance().equals(p.cast()))face(b,m,at.add(0,.06,0),side.multiply(size*2),side.crossProduct(UP).multiply(size*2),row,frame,alpha);
                    continue;
                }
                if(!ult){
                    if(beat.spec.id().endsWith("spark_slash")){
                        var tip=at.add(f.multiply(1.9)).add(side.multiply(2.4*t-1.2));
                        face(b,m,tip,side.multiply(.39),UP.multiply(.31),row,frame,alpha);
                    }else if(p.dimensions().x<=2){
                        face(b,m,at,side.multiply(.33),UP.multiply(.33),row,frame,alpha);
                    }else if(p.dimensions().x>=3){
                        double radius=Math.min(1.4,p.dimensions().x*.21);
                        face(b,m,at.add(0,.17,0),side.multiply(radius),UP.multiply(radius),row,frame,alpha/2);
                    }
                    continue;
                }
                if(!p.instance().equals(p.cast())&&school!=MagicSchool.FIRE&&school!=MagicSchool.LIGHTNING
                    &&school!=MagicSchool.ICE&&school!=MagicSchool.LIGHT)continue;
                double a=age*.16;
                var radial=new Vec3d(Math.cos(a),0,Math.sin(a));
                var tangent=radial.crossProduct(UP);
                double size=1.1+Math.sin(t*Math.PI)*.85;
                switch(school){
                    case FIRE,LIGHTNING -> {
                        if(p.instance().equals(p.cast()))continue;
                        double width=school==MagicSchool.FIRE?1.59:.75;
                        for(int i=0;i<(low?2:4);i++){
                            double angle=a+i*Math.PI/4;
                            var across=new Vec3d(Math.cos(angle),0,Math.sin(angle));
                            face(b,m,at.add(0,.82,0),across.multiply(width),UP.multiply(2.12),row,(frame+i)%8,alpha);
                        }
                    }
                    case WATER,WIND,GRAVITY,SOUND -> {
                        int layers=low?2:4;
                        for(int i=0;i<layers;i++){
                            double span=switch(school){case GRAVITY->4*(1-t)+.4;case SOUND->.6+((age+i*3)%12)*.36;case WIND->3.6-.6*i;default->1.2+i*.78;};
                            double y=switch(school){case WATER->i*.39;case SOUND->i*.75;case WIND->1.8-i*.4;default->1;};
                            face(b,m,at.add(0,y+.08,0),radial.multiply(span),tangent.add(0,school==MagicSchool.GRAVITY?.6:0,0).multiply(span),row,(frame+i)%8,alpha/2);
                        }
                    }
                    case ICE,EARTH,PLANT -> {
                        for(int i=0;i<8;i++){
                            double angle=Math.TAU*i/8+a*.21;
                            var fleck=at.add(Math.cos(angle)*5,1+Math.sin(a+i),Math.sin(angle)*5);
                            face(b,m,fleck,side.multiply(.27),UP.multiply(.31),row,(frame+i)%8,alpha);
                        }
                    }
                    case CHAOS -> {
                        int count=low?4:9;
                        for(int i=0;i<count;i++){
                            double angle=Math.TAU*i/count;
                            double travel=2+i%3;
                            var base=at.add(Math.cos(angle)*travel,3*t,Math.sin(angle)*travel);
                            face(b,m,base.add(0,.58,0),new Vec3d(-Math.sin(angle),0,Math.cos(angle)).multiply(.89),UP.multiply(.58),row,(frame+i)%8,alpha);
                        }
                    }
                    case POISON -> { /* Rendered only by MetalPoisonArt. */ }
                    case METAL,BLOOD -> {
                        // Their actual shield/dragon shapes are already drawn by the school renderers.
                    }
                    case SPATIAL -> {
                        double length=Math.min(24,p.dimensions().z);
                        if(length<3)continue;
                        var tip=at.add(f.multiply(length*.5));
                        face(b,m,tip,f.multiply(length*.48),UP.add(side.multiply(.75)).multiply(size),row,frame,alpha);
                    }
                    case LIGHT,SHADOW,CHRONO -> {
                        var center=at.add(0,school==MagicSchool.LIGHT?4:2.7,0);
                        var across=at.crossProduct(UP).normalize();
                        face(b,m,center,across.multiply(size*1.5),UP.multiply(school==MagicSchool.LIGHT?4:size*1.5),row,school==MagicSchool.CHRONO&&t>.28?2:frame,alpha);
                    }
                }
            }
            var built=b.endNullable();if(built!=null)BufferRenderer.drawWithGlobalProgram(built);
            RenderSystem.setShader(GameRenderer::getPositionColorProgram);
            var solids=Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS,VertexFormats.POSITION_COLOR);
            for(var beat:materials.values()){
                var event=beat.p;
                if(!beat.spec.ultimate()||event.phase()==TELEGRAPH||event.origin().squaredDistanceTo(camera)>48*48)continue;
                var school=beat.spec.school();
                if(school==MagicSchool.POISON)continue;
                boolean child=!event.cast().equals(event.instance());
                if((child&&school!=MagicSchool.FIRE&&school!=MagicSchool.ICE)||event.phase()==IMPACT)continue;
                double age=clock-beat.start;
                double t=Math.clamp(age/(beat.end-beat.start),0,1);
                UltimateForms.draw(solids,m,school,event.origin().subtract(camera),age,t,low,child);
            }
            var volume=solids.endNullable();if(volume!=null)BufferRenderer.drawWithGlobalProgram(volume);
        }finally{RenderSystem.depthMask(true);RenderSystem.enableCull();RenderSystem.disableBlend();}
    }
    /** Bespoke shapes own these silhouettes. The pose, sound and receipt-backed particles remain. */
    private static boolean hasOwnAtlasReplacement(String path){
        return switch(path){
            case "earth_continental_fracture","fire_serpent_surge","fire_thermal_vortex","lightning_thunder_lance",
                "light_divine_retribution","shadow_eclipse_annihilation","sound_cacophony_ruin",
                "gravity_event_horizon","spatial_reality_severance","chrono_absolute_stasis","chaos_genesis_collapse"->true;
            default->false;
        };
    }
    private static void face(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d right,Vec3d up,int row,int frame,int alpha){
        double clearance=at.length()-Math.max(right.length(),up.length());
        if(clearance<.25)return;
        alpha=(int)(alpha*Math.min(1,clearance/1.35));
        for(int i=0;i<4;i++){
            int u=i==1||i==2?1:0,v=i<2?1:0;
            var pos=at.add(right.multiply(u*2-1)).add(up.multiply(1-v*2));
            b.vertex(m,(float)pos.x,(float)pos.y,(float)pos.z).texture((frame+.012f+.976f*u)/8,(row+.012f+.976f*v)/17).color(255,255,255,alpha);
        }
    }
}
