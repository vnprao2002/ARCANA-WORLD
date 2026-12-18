package com.arcanaworld.client;

import com.arcanaworld.client.vfx.SpellMesh;
import com.arcanaworld.magic.*;
import com.arcanaworld.network.CastIntentPayload;
import com.arcanaworld.presentation.AimFootprint;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.*;
import net.minecraft.client.util.InputUtil;
import net.minecraft.nbt.*;
import net.minecraft.text.Text;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.*;
import net.minecraft.world.RaycastContext;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;

/** Local aim only. Never sends a block position or predicts a combat outcome. */
final class SpellTargetingPreview {
    private static final Set<String> POINT=Set.of("SPHERE","SINGLE","CYLINDER","SKYFALL","HEXAGON",
        "ROOT_PATCH","RECTANGLE_ZONE","GRID","CONVERGENCE","BLADE_STORM","CLOUD","RAIN",
        "CONSTELLATION_BURST","PILLAR","CLONE_SEQUENCE","ECLIPSE","RESONANCE_BURST","ERUPTION_SPHERE",
        "GRAVITY_FIELD","SINGULARITY","HORIZON","PORTAL_BARRAGE","TIME_FIELD","STASIS","TRAP","CLUSTER_NOVA","GENESIS");
    private static final Map<String,SpellProgram> programs=new HashMap<>();
    private static KeyBinding cancelKey;
    private static SpellProgram aiming,windup;
    static int activeSlot(){return aiming==null?-1:slot;}
    static boolean targeting(){return aiming!=null;}
    static void inspect(MinecraftClient mc,String id){
        start(read(id),-1,mc.player.getUuid());updateAim(mc);
    }
    private static void start(SpellProgram program,int key,UUID caster){aiming=program;slot=key;owner=caster;}
    private static void startup(NbtCompound state,NbtCompound school){
        windup=null;
        if(school==null||state.getLong("startup")<=0)return;
        for(var value:school.getList("skills",NbtElement.COMPOUND_TYPE)){
            var row=(NbtCompound)value;
            if(row.getInt("slot")==state.getInt("casting_slot")){
                var p=read(row.getString("id"));
                if(p!=null&&!POINT.contains(p.shape()))windup=p;
                break;
            }
        }
    }
    private static int slot,ignoreUntilUp=-1;
    private static UUID owner;
    private static Vec3d point;
    private static String status;
    private static final Vec3d UP=new Vec3d(0,1,0);
    static void register(){
        cancelKey=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.arcanaworld.cancel_aim",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_X,"category.arcanaworld.skills"));
        WorldRenderEvents.LAST.register(SpellTargetingPreview::render);
        HudRenderCallback.EVENT.register((d,counter)->{
            var mc=MinecraftClient.getInstance();
            if(aiming==null||!ArcanaPresentation.hudVisible(mc))return;
            String label=Text.translatable("hud.arcanaworld."+status).getString()+"  ["+cancelKey.getBoundKeyLocalizedText().getString()+"] "+Text.translatable("key.arcanaworld.cancel_aim").getString();
            int width=d.getScaledWindowWidth();
            var layout=HudClearance.sample(mc).fit();
            var band=layout.cast();
            if(!band.present())return;
            label=mc.textRenderer.trimToWidth(label,Math.max(1,band.width()-10));
            int y=band.y()+2;
            int labelWidth=mc.textRenderer.getWidth(label);
            d.fill(width/2-labelWidth/2-4,y-2,width/2+(labelWidth+1)/2+4,y+10,0x9824211c);
            d.drawCenteredTextWithShadow(mc.textRenderer,label,width/2,y,0xff000000|color());
        });
    }
    static SpellProgram read(String id){
        return programs.computeIfAbsent(id,key->{
            try(var stream=SpellTargetingPreview.class.getResourceAsStream("/data/arcanaworld/spell_programs/"+net.minecraft.util.Identifier.of(key).getPath()+".json")){
                if(stream==null)return null;
                var p=SpellProgram.parse(JsonParser.parseReader(new InputStreamReader(stream,StandardCharsets.UTF_8)).getAsJsonObject());
                return p.id().equals(key)?p:null;
            }catch(Exception ex){com.arcanaworld.ArcanaWorld.LOGGER.warn("Invalid aim descriptor {}",key,ex);return null;}
        });
    }
    static void cancel(){aiming=null;point=null;owner=null;}
    private static void send(MinecraftClient mc,int index){
        ClientPlayNetworking.send(new CastIntentPayload(index,mc.player.getRotationVec(1),Optional.empty()));
    }
    static void input(MinecraftClient mc,KeyBinding[] keys,NbtCompound state){
        boolean abort=false;
        while(cancelKey.wasPressed())abort=true;
        var school=ArcanaPresentation.activeRow(state);
        boolean valid=mc.player!=null&&mc.world!=null&&mc.currentScreen==null&&mc.isWindowFocused()
            &&mc.player.isAlive()&&!mc.player.isSpectator()&&ClientPlayNetworking.canSend(CastIntentPayload.ID);
        if(aiming!=null&&(!valid||school==null||!owner.equals(mc.player.getUuid())||!AimFootprint.sameSchool(aiming.id(),school.getString("id"))))abort=true;
        startup(state,school);
        if(abort||!valid){
            if(aiming!=null&&slot>=0)ignoreUntilUp=slot;
            cancel();
        }
        for(int i=0;i<4;i++)while(keys[i].wasPressed()){
            if(!valid||aiming!=null||abort||i==ignoreUntilUp)continue;
            if(school!=null)for(var e:school.getList("skills",NbtElement.COMPOUND_TYPE)){
                var row=(NbtCompound)e;
                if(row.getInt("slot")!=i+1||!row.getBoolean("unlocked")||row.getInt("windup")<=0)continue;
                var program=read(row.getString("id"));
                if(program!=null&&POINT.contains(program.shape())){
                    start(program,i,mc.player.getUuid());break;
                }
            }
            if(aiming==null)send(mc,i);
        }
        if(ignoreUntilUp>=0&&!keys[ignoreUntilUp].isPressed())ignoreUntilUp=-1;
        if(aiming==null)return;
        if(slot<0){cancel();return;}
        if(!keys[slot].isPressed()){int index=slot;cancel();send(mc,index);return;}
        updateAim(mc);
    }
    private static void updateAim(MinecraftClient mc){
        double range=aiming.value("range");
        var player=mc.player;
        point=SpellRuntime.sightPoint(player,range);
        var eye=player.getEyePos();
        status=eye.distanceTo(point)>=range-.001?"range":"aim";
        if(Set.of("SKYFALL","HEXAGON","ROOT_PATCH","PILLAR","ERUPTION_SPHERE","RECTANGLE_ZONE").contains(aiming.shape()))
            point=SpellShapes.groundAt(mc.world,point);
        double fall=aiming.optional("fall_height",0);
        var pos=BlockPos.ofFloored(point);
        if(player.squaredDistanceTo(point)>Math.pow(range+1.5,2))status="range";
        if(!mc.world.isChunkLoaded(pos)||!mc.world.getWorldBorder().contains(pos)
            ||fall>0&&mc.world.raycast(new RaycastContext(point.add(0,fall,0),point.add(0,.03,0),RaycastContext.ShapeType.COLLIDER,RaycastContext.FluidHandling.NONE,player)).getType()!=HitResult.Type.MISS)
            status="blocked";
    }
    private static int color(){if(aiming==null)return 0x80cddd;return switch(status){case "range"->0xe8be72;case "blocked"->0xf2897b;default->0xc4dfb0;};}
    private static void render(WorldRenderContext ctx){
        var mc=MinecraftClient.getInstance();
        if(ctx.matrixStack()==null||!ArcanaPresentation.hudVisible(mc))return;
        if(aiming==null){
            if(windup!=null)drawStartup(ctx,mc,windup);
            return;
        }
        if(point==null)return;
        var center=point.subtract(ctx.camera().getPos()).add(0,.045,0);
        var m=ctx.matrixStack().peek().getPositionMatrix();
        RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();RenderSystem.disableCull();RenderSystem.depthMask(false);
        try{
            RenderSystem.setShader(GameRenderer::getPositionColorProgram);
            var b=Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS,VertexFormats.POSITION_COLOR);
            var f=Vec3d.fromPolar(0,mc.player.getYaw());
            var right=f.crossProduct(UP);
            // One advisory outline rather than a luminous cage. It is not a second hitbox.
            if(Set.of("RAIN","CYLINDER","HORIZON").contains(aiming.shape()))center=center.subtract(UP);
            for(var mark:AimFootprint.outline(aiming.shape(),aiming.optional("radius",0),
                                              aiming.optional("width",0),aiming.optional("length",0))){
                var a=pointOnPlane(center,f,right,mark.from());
                var z=pointOnPlane(center,f,right,mark.to());
                groundLine(b,m,a,z,142);
            }
            groundLine(b,m,center.subtract(f.multiply(.22)),center.add(f.multiply(.22)),196);
            groundLine(b,m,center.subtract(right.multiply(.22)),center.add(right.multiply(.22)),196);
            var built=b.endNullable();if(built!=null)BufferRenderer.drawWithGlobalProgram(built);
        }finally{RenderSystem.depthMask(true);RenderSystem.enableCull();RenderSystem.disableBlend();}
    }
    private static Vec3d pointOnPlane(Vec3d center,Vec3d forward,Vec3d right,AimFootprint.Point point){
        return center.add(forward.multiply(point.forward())).add(right.multiply(point.right()));
    }
    private static void groundLine(BufferBuilder b,Matrix4f m,Vec3d a,Vec3d z,int alpha){
        var side=z.subtract(a).crossProduct(UP).normalize().multiply(.022);
        SpellMesh.kite(b,m,a.subtract(side),z.subtract(side),z.add(side),a.add(side),color(),alpha);
    }
    private static void drawStartup(WorldRenderContext ctx,MinecraftClient mc,SpellProgram p){
        var camera=ctx.camera().getPos();
        var at=mc.player.getBoundingBox().getCenter().subtract(camera);
        var eye=mc.player.getEyePos().subtract(camera);
        var f=Vec3d.fromPolar(0,mc.player.getYaw());
        var side=f.crossProduct(UP);
        double length=p.value("range"),h=p.optional("height",0);
        var m=ctx.matrixStack().peek().getPositionMatrix();
        RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();RenderSystem.disableCull();RenderSystem.depthMask(false);
        try{
            RenderSystem.setShader(GameRenderer::getPositionColorProgram);
            var b=Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS,VertexFormats.POSITION_COLOR);
            switch(p.shape()){
                case "SELF_CONE","CONE" -> {
                    double half=Math.toRadians(p.value("angle")*.5);
                    for(int level:new int[]{-1,1}){
                        var origin=at.add(0,level*h*.5,0);
                        var prev=origin;
                        for(int i=0;i<=20;i++){
                            double a=half*(i*.1-1);
                            var next=origin.add(f.multiply(length*Math.cos(a))).add(side.multiply(length*Math.sin(a)));
                            line(b,m,prev,next);prev=next;
                        }
                        line(b,m,prev,origin);
                    }
                }
                case "WALL" -> {
                    var center=SpellShapes.groundAt(mc.world,mc.player.getPos().add(f.multiply(length)));
                    int w=p.ticks("width");
                    var seen=new HashSet<BlockPos>();
                    for(int i=0;i<w;i++){
                        var pos=BlockPos.ofFloored(center.add(side.multiply(i-(w-1)*.5)));
                        if(!seen.add(pos))continue;
                        var base=Vec3d.ofBottomCenter(pos).subtract(camera);
                        for(int j=0;j<=h;j++)ring(b,m,base.add(0,j+.035,0),new Vec3d(1,0,0),new Vec3d(0,0,1),Math.sqrt(.5),4);
                    }
                }
                case "BOX","REALITY_CLEAVE","ERUPTION_LINE","RIFT_LINE" -> {
                    var rear=p.shape().equals("BOX")?at:eye;
                    for(int sign:new int[]{-1,1}){
                        var offset=side.multiply(p.value("width")*.5);
                        var left=rear.add(0,sign*h*.5,0).subtract(offset);
                        var right=left.add(offset.multiply(2));
                        line(b,m,left,right);line(b,m,left,left.add(f.multiply(length)));
                        line(b,m,right,right.add(f.multiply(length)));
                        line(b,m,left.add(f.multiply(length)),right.add(f.multiply(length)));
                    }
                }
                case "DOME","SELF_GROVE","SELF_HEAL","SELF_SHATTER","SELF_SPHERE" ->
                    ring(b,m,at,f,side,p.value("radius"),48);
                case "SWAP" -> {
                    var end=SpellRuntime.sightPoint(mc.player,length).subtract(camera);
                    line(b,m,at,end);ring(b,m,at,f,side,p.value("radius"),32);
                    ring(b,m,end,f,side,.35,16);
                }
            }
            var built=b.endNullable();if(built!=null)BufferRenderer.drawWithGlobalProgram(built);
        }finally{RenderSystem.depthMask(true);RenderSystem.enableCull();RenderSystem.disableBlend();}
    }
    private static void ring(BufferBuilder b,Matrix4f m,Vec3d at,Vec3d u,Vec3d v,double r,int n){
        Vec3d prev=null;
        for(int i=0;i<=n;i++){
            double a=Math.TAU*i/n+(n==4?Math.PI/4:n==6?Math.PI/6:0);
            var next=at.add(u.multiply(Math.cos(a)*r)).add(v.multiply(Math.sin(a)*r));
            if(prev!=null)line(b,m,prev,next);
            prev=next;
        }
    }
    private static void line(BufferBuilder b,Matrix4f m,Vec3d a,Vec3d z){
        var side=z.subtract(a).crossProduct(a).normalize().multiply(.036);
        SpellMesh.kite(b,m,a.subtract(side),z.subtract(side),z.add(side),a.add(side),color(),214);
    }
}
