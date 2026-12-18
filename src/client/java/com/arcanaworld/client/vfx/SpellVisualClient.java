package com.arcanaworld.client.vfx;

import com.arcanaworld.client.RuntimeProtocolClient;
import com.arcanaworld.client.vfx.core.VfxPerformanceConfig;
import com.arcanaworld.registry.SpellPresentationRegistry;
import com.arcanaworld.vfx.*;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.resource.*;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.particle.*;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.SimpleParticleType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.resource.ResourceType;
import net.minecraft.resource.ResourceManager;
import net.minecraft.sound.SoundEvents;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

/** One accepted release event, one immediate emitter; native particle engine owns aftermath/cleanup. */
public final class SpellVisualClient {
    private static long acceptedReleases,createdParticles,presentedFrames;
    private static float lastPresentedAge;
    private static long emittingInstance,lastPresentedInstance;
    private static SlashVisualDefinition style;
    /** Read-only counters for the optional real-client QA probe; never drive gameplay or emission. */
    public static long[] presentationCounters(){return new long[]{acceptedReleases,createdParticles,presentedFrames};}
    public static float lastPresentedAge(){return lastPresentedAge;}
    public static long lastPresentedInstance(){return lastPresentedInstance;}
    public static void initialize(){
        ResourceManagerHelper.registerBuiltinResourcePack(Identifier.of("arcanaworld","spell_audio"),FabricLoader.getInstance().getModContainer("arcanaworld").orElseThrow(),ResourcePackActivationType.ALWAYS_ENABLED);
        ParticleFactoryRegistry.getInstance().register(SpellPresentationRegistry.SPARK_SLASH,Factory::new);
        ParticleFactoryRegistry.getInstance().register(SpellPresentationRegistry.SPARK_SLASH_HIT,ImpactFactory::new);
        ResourceManagerHelper.get(ResourceType.CLIENT_RESOURCES).registerReloadListener(new SimpleSynchronousResourceReloadListener(){
            @Override public Identifier getFabricId(){return Identifier.of("arcanaworld","slash_material");}
            @Override public void reload(ResourceManager manager){
                try(var reader=manager.getResource(Identifier.of("arcanaworld","vfx/fire_spark_slash.json")).orElseThrow().getReader()){
                    style=SlashVisualDefinition.read(com.google.gson.JsonParser.parseReader(reader).getAsJsonObject());
                }catch(java.io.IOException failure){throw new IllegalStateException("Cannot load slash presentation",failure);}
            }
        });
        VfxPerformanceConfig.load(MinecraftClient.getInstance());
        RuntimeProtocolClient.visualEvents(message->{
            if(!message.get("skill").getAsString().equals("arcanaworld:fire_spark_slash")||!message.get("phase").getAsString().equals("RELEASE")||!message.has("ox"))return;
            var client=MinecraftClient.getInstance();if(client.world==null||client.player==null||style==null)return;
            acceptedReleases++;
            var origin=new Vec3d(message.get("ox").getAsDouble(),message.get("oy").getAsDouble(),message.get("oz").getAsDouble());
            var aim=new Vec3d(message.get("ax").getAsDouble(),message.get("ay").getAsDouble(),message.get("az").getAsDouble());
            float lod=VfxPerformanceConfig.distanceLodScale(origin,client.gameRenderer.getCamera().getPos());if(lod<=0)return;
            var budget=new VfxParticleBudget(message.get("cast").getAsLong(),VfxSkillClass.NORMAL,VfxPerformanceConfig.qualityPreset(),client.getCurrentFps(),0);
            budget.updatePolicy(VfxPerformanceConfig.qualityPreset(),client.getCurrentFps(),0,lod);
            // A single directional blade shares one instance budget. FPS/LOD policy is applied once.
            if(budget.tryEmit(1)>0){
                emittingInstance=message.get("cast").getAsLong();
                try{client.world.addParticle(SpellPresentationRegistry.SPARK_SLASH,origin.x,origin.y,origin.z,aim.x,aim.y,aim.z);}finally{emittingInstance=0;}
            }
            debris(client.world,budget,origin.add(aim.multiply(1.1)),aim,style.releaseEmbers(),style.releaseSmoke());
            if(message.has("hits")){
                var hits=message.getAsJsonArray("hits");
                for(int i=0;i<Math.min(3,hits.size());i++){
                    var hit=hits.get(i).getAsJsonObject();var point=new Vec3d(hit.get("x").getAsDouble(),hit.get("y").getAsDouble(),hit.get("z").getAsDouble());
                    if(budget.tryEmit(1)>0)client.world.addParticle(SpellPresentationRegistry.SPARK_SLASH_HIT,point.x,point.y,point.z,0,0,0);
                    debris(client.world,budget,point,aim,style.impactEmbers(),style.impactSmoke());
                    if(i==0)client.world.playSound(point.x,point.y,point.z,SoundEvents.ITEM_FIRECHARGE_USE,SoundCategory.PLAYERS,.35f,1.2f,false);
                }
            }
            client.world.playSound(origin.x,origin.y,origin.z,SpellPresentationRegistry.SPARK_SLASH_SOUND,SoundCategory.PLAYERS,.7f,1,false);
        });
    }
    private static void debris(ClientWorld world,VfxParticleBudget budget,Vec3d point,Vec3d aim,int embers,int smoke){
        // The policy factor scales decorations as well as the allowance, exactly once per purpose.
        double density=budget.effectiveBudget()/(double)VfxBudgetPolicy.NORMAL_HARD_CAP;
        int flames=(int)Math.floor(embers*density),haze=(int)Math.floor(smoke*density);
        var reference=Math.abs(aim.y)>.95?new Vec3d(0,0,1):new Vec3d(0,1,0);
        var right=reference.crossProduct(aim).normalize();var up=aim.crossProduct(right).normalize();
        for(int i=0;i<flames+haze;i++)if(budget.tryEmit(1)>0){
            double angle=i*2.3999632297;
            var velocity=i<flames?aim.multiply(.07).add(right.multiply(.035+.02*Math.cos(angle))).add(up.multiply(-.025+.015*Math.sin(angle))):up.multiply(.025).subtract(aim.multiply(.015));
            world.addParticle(i<flames?ParticleTypes.SMALL_FLAME:ParticleTypes.SMOKE,point.x,point.y,point.z,velocity.x,velocity.y,velocity.z);
        }
    }
    private static final class Impact extends SpriteBillboardParticle {
        private final SpriteProvider frames;
        Impact(ClientWorld world,double x,double y,double z,SpriteProvider frames){super(world,x,y,z,0,0,0);this.frames=frames;maxAge=6;scale=.24f;collidesWithWorld=false;velocityX=velocityY=velocityZ=0;setSpriteForAge(frames);}
        @Override public void tick(){super.tick();setSpriteForAge(frames);}
        @Override public ParticleTextureSheet getType(){return ParticleTextureSheet.PARTICLE_SHEET_TRANSLUCENT;}
        @Override public int getBrightness(float delta){return 0xF000F0;}
    }
    private record ImpactFactory(SpriteProvider frames) implements ParticleFactory<SimpleParticleType>{
        @Override public Particle createParticle(SimpleParticleType type,ClientWorld world,double x,double y,double z,double vx,double vy,double vz){return new Impact(world,x,y,z,frames);}
    }
    private static final class Slash extends SpriteBillboardParticle {
        private final Vec3d forward,right,up;
        private final SpriteProvider flameFrames;
        private final long instance;
        private final int segments;
        private final SlashVisualDefinition material;
        Slash(ClientWorld world,double x,double y,double z,double ax,double ay,double az,SpriteProvider sprites){
            super(world,x,y,z,0,0,0);material=style;flameFrames=sprites;velocityX=velocityY=velocityZ=0;instance=emittingInstance;
            forward=new Vec3d(ax,ay,az).normalize();
            var reference=Math.abs(forward.y)>.95?new Vec3d(0,0,1):new Vec3d(0,1,0);
            right=reference.crossProduct(forward).normalize();up=forward.crossProduct(right).normalize();
            segments=Math.max(6,Math.min(16,Math.round(12*VfxPerformanceConfig.geometryQualityScale())));
            maxAge=8;setSpriteForAge(flameFrames);collidesWithWorld=false;
            setBoundingBox(new net.minecraft.util.math.Box(x-4,y-4,z-4,x+4,y+4,z+4));
        }
        @Override public ParticleTextureSheet getType(){return ParticleTextureSheet.PARTICLE_SHEET_TRANSLUCENT;}
        @Override public void tick(){
            // The emitter stays at the release origin. Only its world-space blade geometry moves.
            // Avoid Particle.move() repositioning this enlarged culling box as a physical body.
            prevPosX=x;prevPosY=y;prevPosZ=z;if(++age>=maxAge)markDead();else setSpriteForAge(flameFrames);
        }
        private Vec3d point(Vec3d anchor,SlashSweepGeometry.Point p){
            return anchor.add(right.multiply(p.lateral())).add(up.multiply(p.vertical())).add(forward.multiply(p.forward()));
        }
        @Override public void buildGeometry(net.minecraft.client.render.VertexConsumer out,net.minecraft.client.render.Camera camera,float delta){
            presentedFrames++;lastPresentedAge=age+delta;lastPresentedInstance=instance;
            double time=age+delta,head=SlashSweepGeometry.head(time);
            float fade=(float)SlashSweepGeometry.opacity(time);if(head<.001||fade<=0)return;
            var anchor=new Vec3d(x,y,z).subtract(camera.getPos());
            for(int i=0;i<segments;i++){
                double a=head*i/segments,b=head*(i+1)/segments;
                double width=material.bodyHalfWidth();
                var first=SlashSweepGeometry.section(a,time,width);var second=SlashSweepGeometry.section(b,time,width);
                Vec3d[] points={point(anchor,first.outer()),point(anchor,first.inner()),point(anchor,second.inner()),point(anchor,second.outer())};
                float ua=(float)(getMinU()+(getMaxU()-getMinU())*a),ub=(float)(getMinU()+(getMaxU()-getMinU())*b);
                float top=getMinV(),bottom=getMaxV();
                float[] u={ua,ua,ub,ub},v={top,bottom,bottom,top};
                for(int index:new int[]{0,1,2,3,3,2,1,0}){var p=points[index];out.vertex((float)p.x,(float)p.y,(float)p.z).texture(u[index],v[index]).color(1f,1f,1f,fade*.95f).light(0xF000F0);}
            }
        }
    }
    private record Factory(SpriteProvider sprites) implements ParticleFactory<SimpleParticleType>{
        @Override public Particle createParticle(SimpleParticleType type,ClientWorld world,double x,double y,double z,double vx,double vy,double vz){createdParticles++;return new Slash(world,x,y,z,vx,vy,vz,sprites);}
    }
    private SpellVisualClient(){}
}
