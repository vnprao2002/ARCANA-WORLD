package com.arcanaworld.client;

import com.arcanaworld.client.vfx.SpellMesh;
import com.arcanaworld.magic.*;
import com.arcanaworld.network.CastIntentPayload;
import com.arcanaworld.network.YinYangCastPayload;
import com.arcanaworld.magic.yinyang.YinYangAim;
import com.arcanaworld.magic.yinyang.YinYangRules;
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
import net.minecraft.util.math.*;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;

/** Local aim only. Never sends a block position or predicts a combat outcome. */
final class SpellTargetingPreview {
    private static final Map<String,SpellProgram> programs=new HashMap<>();
    private static KeyBinding cancelKey;
    private static SpellProgram aiming,windup;
    static int activeSlot(){return aiming==null?-1:slot;}
    static boolean targeting(){return aiming!=null;}
    static void inspect(MinecraftClient mc,String id){
        var p=read(id);
        if(p!=null&&mc.player!=null&&mc.world!=null){start(p,-1,mc.player.getUuid());updateAim(mc);}
    }
    private static void start(SpellProgram program,int key,UUID caster){aiming=program;slot=key;owner=caster;}
    private static void startup(MinecraftClient mc,NbtCompound state,NbtCompound school){
        windup=null;windupWall=null;
        if(school==null||school.contains("revision")||state.getLong("startup")<=0)return;
        for(var value:school.getList("skills",NbtElement.COMPOUND_TYPE)){
            var row=(NbtCompound)value;
            if(row.getInt("slot")==state.getInt("casting_slot")){
                var p=read(row.getString("id"));
                if(p!=null&&switch(SpellAim.mode(p.shape())){case CASTER,DIRECTION,WALL->true;default->false;}){
                    windup=p;
                    if(mc.player!=null&&p.shape().equals("WALL"))
                        windupWall=SpellAim.wallGuide(mc.player,p,mc.player.getRotationVec(1));
                }
                break;
            }
        }
    }
    private static int slot,ignoreUntilUp=-1;
    private static long formRevision;
    private static UUID owner;
    private static SpellAim.Pick selection;
    private static SpellAim.WallGuide aimingWall,windupWall;
    private static String status="aim";
    private static final Vec3d UP=new Vec3d(0,1,0);
    static void register(){
        cancelKey=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.arcanaworld.cancel_aim",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_X,"category.arcanaworld.skills"));
        WorldRenderEvents.LAST.register(SpellTargetingPreview::render);
        HudRenderCallback.EVENT.register((d,counter)->{
            var mc=MinecraftClient.getInstance();
            if(aiming==null||!ArcanaPresentation.hudVisible(mc))return;
            String label=Text.translatable("hud.arcanaworld."+status).getString()+"  ["+cancelKey.getBoundKeyLocalizedText().getString()+"] "+Text.translatable("key.arcanaworld.cancel_aim").getString();
            var layout=HudClearance.sample(mc).fit();
            // Aim feedback belongs beside the skill strip when possible, not over the target.
            var band=layout.feedback().present()?layout.feedback():layout.cast();
            if(!band.present())return;
            label=mc.textRenderer.trimToWidth(label,Math.max(1,band.width()-8));
            int x=band.x()+band.width()/2;
            int y=band.y()+Math.max(0,(band.height()-mc.textRenderer.fontHeight)/2);
            int labelWidth=mc.textRenderer.getWidth(label);
            d.fill(x-labelWidth/2-3,band.y(),x+(labelWidth+1)/2+3,band.bottom(),0xb324211c);
            d.drawCenteredTextWithShadow(mc.textRenderer,label,x,y,0xff000000|color());
        });
    }
    static SpellProgram read(String id){
        if(id.startsWith(YinYangRules.ID+"_"))return YinYangRules.find(id).map(YinYangAim::program).orElse(null);
        return programs.computeIfAbsent(id,key->{
            try(var stream=SpellTargetingPreview.class.getResourceAsStream("/data/arcanaworld/spell_programs/"+net.minecraft.util.Identifier.of(key).getPath()+".json")){
                if(stream==null)return null;
                var p=SpellProgram.parse(JsonParser.parseReader(new InputStreamReader(stream,StandardCharsets.UTF_8)).getAsJsonObject());
                return p.id().equals(key)?p:null;
            }catch(Exception ex){com.arcanaworld.ArcanaWorld.LOGGER.warn("Invalid aim descriptor {}",key,ex);return null;}
        });
    }
    static void cancel(){aiming=null;selection=null;aimingWall=null;owner=null;status="aim";}
    private static void send(MinecraftClient mc,int index,long revision){
        if(revision>0){
            if(ClientPlayNetworking.canSend(YinYangCastPayload.ID))
                ClientPlayNetworking.send(new YinYangCastPayload(index+1,revision,mc.player.getRotationVec(1)));
        }else ClientPlayNetworking.send(new CastIntentPayload(index,mc.player.getRotationVec(1),Optional.empty()));
    }
    static void input(MinecraftClient mc,KeyBinding[] keys,NbtCompound state){
        boolean abort=false;
        while(cancelKey.wasPressed())abort=true;
        var yin=state.getCompound("yin_yang");
        long revision=yin.getLong("revision");
        var school=revision>0?yin:ArcanaPresentation.activeRow(state);
        boolean valid=mc.player!=null&&mc.world!=null&&mc.currentScreen==null&&mc.isWindowFocused()
            &&mc.player.isAlive()&&!mc.player.isSpectator()&&ClientPlayNetworking.canSend(CastIntentPayload.ID);
        if(aiming!=null&&(!valid||school==null||!owner.equals(mc.player.getUuid())||!AimFootprint.sameSchool(aiming.id(),school.getString("id"))||formRevision!=revision))abort=true;
        startup(mc,state,school);
        if(abort||!valid){
            if(aiming!=null&&slot>=0)ignoreUntilUp=slot;
            cancel();
        }
        for(int i=0;i<4;i++)while(keys[i].wasPressed()){
            if(!valid||aiming!=null||abort||i==ignoreUntilUp)continue;
            if(school!=null)for(var e:school.getList("skills",NbtElement.COMPOUND_TYPE)){
                var row=(NbtCompound)e;
                if(row.getInt("slot")!=i+1||!row.getBoolean("unlocked"))continue;
                var program=read(row.getString("id"));
                if(program!=null){
                    start(program,i,mc.player.getUuid());formRevision=revision;break;
                }
            }
            if(aiming==null&&revision==0)send(mc,i,0);
        }
        if(ignoreUntilUp>=0&&!keys[ignoreUntilUp].isPressed())ignoreUntilUp=-1;
        if(aiming==null)return;
        if(slot<0){cancel();return;}
        // Compute against the latest camera before key-up. Releasing a red placement consumes nothing.
        updateAim(mc);
        if(!keys[slot].isPressed()){
            int index=slot;boolean ready=selection!=null&&selection.valid();
            cancel();
            if(ready)send(mc,index,formRevision);
            else mc.inGameHud.setOverlayMessage(Text.translatable("hud.arcanaworld.blocked"),false);
        }
    }
    private static void updateAim(MinecraftClient mc){
        var direction=mc.player.getRotationVec(1);
        aimingWall=aiming.shape().equals("WALL")?SpellAim.wallGuide(mc.player,aiming,direction):null;
        selection=aimingWall==null?SpellAim.select(mc.player,aiming,direction):aimingWall.pick();
        if(aiming.id().startsWith(YinYangRules.ID+"_")){
            var skill=YinYangRules.find(aiming.id()).orElseThrow();
            if(!YinYangAim.zoneAvailable(mc.world,selection.point(),skill))
                selection=new SpellAim.Pick(selection.mode(),selection.point(),selection.entity(),SpellAim.Status.BLOCKED);
        }
        status=switch(selection.status()){case READY->aimingWall==null?"aim":"wall_direction";case LIMIT->"range";case BLOCKED->"blocked";};
    }
    private static int color(){if(aiming==null)return 0x80cddd;return switch(status){case "range"->0xe8be72;case "blocked"->0xf2897b;default->0xc4dfb0;};}
    private static void render(WorldRenderContext ctx){
        var mc=MinecraftClient.getInstance();
        if(ctx.matrixStack()==null||!ArcanaPresentation.hudVisible(mc))return;
        if(aiming==null){
            if(windup!=null)drawStartup(ctx,mc,windup);
            return;
        }
        if(selection==null)return;
        if(selection.mode()==SpellAim.Mode.CASTER||selection.mode()==SpellAim.Mode.DIRECTION||selection.mode()==SpellAim.Mode.WALL){
            drawStartup(ctx,mc,aiming);return;
        }
        var center=selection.point().subtract(ctx.camera().getPos()).add(0,.045,0);
        var m=ctx.matrixStack().peek().getPositionMatrix();
        RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();RenderSystem.disableCull();RenderSystem.depthMask(false);
        try{
            RenderSystem.setShader(GameRenderer::getPositionColorProgram);
            var b=Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS,VertexFormats.POSITION_COLOR);
            // HEXAGON admission has world +X as a face normal; it does not rotate with the caster.
            var f=AimFootprint.worldAligned(aiming.shape())?new Vec3d(1,0,0):Vec3d.fromPolar(0,mc.player.getYaw());
            var right=f.crossProduct(UP);
            // One advisory outline rather than a luminous cage. It is not a second hitbox.
            if(Set.of("RAIN","CYLINDER","HORIZON").contains(aiming.shape()))center=center.subtract(UP);
            if(selection.mode()==SpellAim.Mode.ENTITY){
                var from=mc.player.getEyePos().subtract(ctx.camera().getPos());
                line(b,m,from,center);
                if(selection.entity()!=null)ring(b,m,center,f,right,Math.max(.3,selection.entity().getWidth()*.6),12);
                if(aiming.shape().equals("SWAP"))ring(b,m,mc.player.getPos().subtract(ctx.camera().getPos()).add(0,.07,0),f,right,aiming.value("radius"),32);
            }else for(var mark:AimFootprint.outline(aiming.shape(),aiming.optional("radius",0),
                                              aiming.optional("width",0),aiming.optional("length",0))){
                var a=pointOnPlane(center,f,right,mark.from());
                var z=pointOnPlane(center,f,right,mark.to());
                groundLine(b,m,a,z,142);
            }
            var mainAxis=f;
            var otherAxis=right;
            if(!selection.valid()){
                // Rejected previews use a diagonal cross, so the state isn't conveyed by hue alone.
                mainAxis=f.add(right).normalize();
                otherAxis=f.subtract(right).normalize();
            }
            groundLine(b,m,center.subtract(mainAxis.multiply(.25)),center.add(mainAxis.multiply(.25)),206);
            groundLine(b,m,center.subtract(otherAxis.multiply(.25)),center.add(otherAxis.multiply(.25)),206);
            var built=b.endNullable();if(built!=null)BufferRenderer.drawWithGlobalProgram(built);
        }finally{RenderSystem.depthMask(true);RenderSystem.enableCull();RenderSystem.disableBlend();}
    }
    private static Vec3d pointOnPlane(Vec3d center,Vec3d forward,Vec3d right,AimFootprint.Point point){
        return center.add(forward.multiply(point.forward())).add(right.multiply(point.right()));
    }
    private static void groundLine(BufferBuilder b,Matrix4f m,Vec3d a,Vec3d z,int alpha){
        var perpendicular=z.subtract(a).crossProduct(UP).normalize();
        var side=perpendicular.multiply(.03);
        var edge=perpendicular.multiply(.046);
        // Outline contrast works on pale blocks and open snow without using a glowing fill.
        SpellMesh.kite(b,m,a.subtract(edge),z.subtract(edge),z.add(edge),a.add(edge),0x181724,Math.min(208,alpha+24));
        var topA=a.add(0,.003,0);var topZ=z.add(0,.003,0);
        SpellMesh.kite(b,m,topA.subtract(side),topZ.subtract(side),topZ.add(side),topA.add(side),color(),alpha);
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
                    var guide=aiming==null?windupWall:aimingWall;
                    if(guide!=null)for(var cell:guide.cells()){
                        var pos=cell.pos();
                        if(!mc.world.isChunkLoaded(pos)||!mc.world.getWorldBorder().contains(pos)||!mc.world.isInBuildLimit(pos))continue;
                        var base=Vec3d.ofBottomCenter(pos).subtract(camera);
                        // Put blocked marks above solid blocks rather than drawing X-ray through them.
                        if(!mc.world.getBlockState(pos).isReplaceable())base=base.add(0,1,0);
                        drawWallMark(b,m,base.add(0,.04,0),cell.status());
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
                case "DASH","BLINK","WAVE","DRAGON_RUSH" -> {
                    var from=mc.player.getPos().subtract(camera).add(0,.09,0);
                    var axis=SpellAim.horizontal(mc.player,mc.player.getRotationVec(1));
                    if(p.id().endsWith(":yin_yang_hoi_nguyet"))axis=axis.negate();
                    var to=SpellAim.blockSight(mc.player,mc.player.getPos().add(0,.7,0),axis,length).subtract(camera).add(0,-.61,0);
                    var edge=side.multiply(p.optional("width",p.optional("radius",1)*2)*.5);
                    line(b,m,from.subtract(edge),to.subtract(edge));
                    line(b,m,from.add(edge),to.add(edge));
                    line(b,m,to.subtract(edge),to.add(edge));
                }
                default -> {
                    boolean cleave=p.id().endsWith(":yin_yang_duong_phach");
                    var origin=cleave?mc.player.getEyePos().add(0,-.39,0):mc.player.getEyePos();
                    var look=cleave?f:mc.player.getRotationVec(1);
                    var to=SpellAim.blockSight(mc.player,origin,look,length).subtract(camera);
                    line(b,m,origin.subtract(camera),to);
                    ring(b,m,to,f,side,Math.max(.19,p.optional("width",.4)*.5),12);
                }
            }
            var built=b.endNullable();if(built!=null)BufferRenderer.drawWithGlobalProgram(built);
        }finally{RenderSystem.depthMask(true);RenderSystem.enableCull();RenderSystem.disableBlend();}
    }
    private static void drawWallMark(BufferBuilder b,Matrix4f m,Vec3d at,SpellAim.WallCellStatus status){
        double pad=.29;
        if(status==SpellAim.WallCellStatus.BLOCKED){
            wallStroke(b,m,at.add(-pad,0,-pad),at.add(pad,0,pad),0xf2897b,116);
            wallStroke(b,m,at.add(-pad,0,pad),at.add(pad,0,-pad),0xf2897b,116);
            return;
        }
        boolean contact=status==SpellAim.WallCellStatus.CONTACT_ONLY;
        double angle=contact?0:Math.PI/4;
        var prev=at.add(Math.cos(angle)*pad,0,Math.sin(angle)*pad);
        for(int i=1;i<=4;i++){
            double theta=angle+i*Math.PI/2;
            var next=at.add(Math.cos(theta)*pad,0,Math.sin(theta)*pad);
            wallStroke(b,m,prev,next,contact?0xe8be72:0xc4dfb0,168);prev=next;
        }
    }
    private static void wallStroke(BufferBuilder b,Matrix4f m,Vec3d a,Vec3d z,int rgb,int alpha){
        var side=z.subtract(a).crossProduct(UP).normalize().multiply(.018);
        SpellMesh.kite(b,m,a.subtract(side),z.subtract(side),z.add(side),a.add(side),rgb,alpha);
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
