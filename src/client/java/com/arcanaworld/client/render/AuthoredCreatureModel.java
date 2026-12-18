package com.arcanaworld.client.render;

import com.google.gson.*;
import net.minecraft.client.model.*;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.entity.Entity;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Own authored geometry and editable animation clips; no Vanilla creature model is used. */
public final class AuthoredCreatureModel<T extends Entity> extends SinglePartEntityModel<T> {
    private final ModelPart root;
    private final Map<String,ModelPart> parts=new HashMap<>();
    private final JsonObject clips;

    public AuthoredCreatureModel(ModelPart root,String asset){
        this.root=root;
        var geometry=read(asset);clips=geometry.getAsJsonObject("clips");
        collect(root,geometry.getAsJsonArray("bones"),null);
    }
    private void collect(ModelPart parent,JsonArray bones,String parentName){
        for(var e:bones){var bone=e.getAsJsonObject();String name=bone.get("name").getAsString();
            String owner=bone.has("parent")?bone.get("parent").getAsString():null;
            if(!Objects.equals(owner,parentName))continue;
            var part=parent.getChild(name);parts.put(name,part);collect(part,bones,name);
        }
    }
    private static JsonObject read(String asset){
        try(var stream=net.minecraft.client.MinecraftClient.getInstance().getResourceManager().open(net.minecraft.util.Identifier.of("arcanaworld","geometry/"+asset+".json"))){
            return JsonParser.parseReader(new InputStreamReader(stream,StandardCharsets.UTF_8)).getAsJsonObject();
        }catch(IOException e){throw new UncheckedIOException(e);}
    }
    public static TexturedModelData data(String asset){
        var geometry=read(asset);var model=new ModelData();
        bake(model.getRoot(),geometry.getAsJsonArray("bones"),null,new float[]{0,0,0});
        return TexturedModelData.of(model,geometry.get("texture_width").getAsInt(),geometry.get("texture_height").getAsInt());
    }
    private static float[] vector(JsonArray array){return new float[]{array.get(0).getAsFloat(),array.get(1).getAsFloat(),array.get(2).getAsFloat()};}
    private static void bake(ModelPartData parent,JsonArray bones,String parentName,float[] parentPivot){
        for(var e:bones){var bone=e.getAsJsonObject();String name=bone.get("name").getAsString();
            if(!Objects.equals(bone.has("parent")?bone.get("parent").getAsString():null,parentName))continue;
            float[] pivot=vector(bone.getAsJsonArray("pivot"));var builder=ModelPartBuilder.create();
            for(var box:bone.getAsJsonArray("boxes")){var b=box.getAsJsonObject();var size=b.getAsJsonArray("box");var uv=b.getAsJsonArray("uv");
                builder.uv(uv.get(0).getAsInt(),uv.get(1).getAsInt()).cuboid(size.get(0).getAsFloat()-pivot[0],size.get(1).getAsFloat()-pivot[1],size.get(2).getAsFloat()-pivot[2],size.get(3).getAsFloat(),size.get(4).getAsFloat(),size.get(5).getAsFloat(),new Dilation(b.has("inflate")?b.get("inflate").getAsFloat():0));
            }
            float[] rotation=bone.has("rotation")?vector(bone.getAsJsonArray("rotation")):new float[]{0,0,0};float radians=(float)Math.PI/180;
            var child=parent.addChild(name,builder,ModelTransform.of(pivot[0]-parentPivot[0],pivot[1]-parentPivot[1],pivot[2]-parentPivot[2],rotation[0]*radians,rotation[1]*radians,rotation[2]*radians));
            bake(child,bones,name,pivot);
        }
    }
    @Override public ModelPart getPart(){return root;}
    @Override public void setAngles(T entity,float limbAngle,float limbDistance,float age,float headYaw,float headPitch){
        root.traverse().forEach(ModelPart::resetTransform);
        apply(limbDistance>.01f?"walk":"idle",limbDistance>.01f?limbAngle*.15f:age/20,Math.min(1,limbDistance*3+ .2f));
        if(entity instanceof com.arcanaworld.entity.CausticSpiderEntity spider){
            if(spider.phase()==com.arcanaworld.entity.CausticSpiderEntity.Phase.ACID_WINDUP)apply("acid_spit",spider.animationSeconds(),1);
            if(spider.chargingOrLeaping()||spider.phase()==com.arcanaworld.entity.CausticSpiderEntity.Phase.LEAP_WINDUP)apply("leap",spider.animationSeconds(),1);
            if(spider.meleeAnimationSeconds()<.4f)apply("attack",spider.meleeAnimationSeconds(),1);
            if(spider.hurtTime>0)apply("hurt",(10-spider.hurtTime)/20f,1);
            if(spider.deathTime>0)apply("death",spider.deathTime/20f,1);
        }
        var head=parts.get("head");if(head!=null){head.yaw+=headYaw*(float)Math.PI/180;head.pitch+=headPitch*(float)Math.PI/180;}
    }
    /** Action time comes from tracked entity animation state, not a gameplay timer invented here. */
    public void apply(String clip,float seconds,float weight){
        if(!clips.has(clip))return;var animation=clips.getAsJsonObject(clip);float length=animation.get("length").getAsFloat();
        float time=animation.get("loop").getAsBoolean()?seconds%length:Math.min(length,seconds);
        for(var entry:animation.getAsJsonObject("bones").entrySet()){
            var part=parts.get(entry.getKey());if(part==null)continue;var keys=entry.getValue().getAsJsonArray();
            for(int i=0;i<keys.size()-1;i++){var a=keys.get(i).getAsJsonObject();var b=keys.get(i+1).getAsJsonObject();
                float from=a.get("time").getAsFloat(),to=b.get("time").getAsFloat();if(time<from||time>to)continue;
                float blend=(time-from)/(to-from);float[] va=vector(a.getAsJsonArray("rotation")),vb=vector(b.getAsJsonArray("rotation"));
                float scale=weight*(float)Math.PI/180;part.pitch+=(va[0]+(vb[0]-va[0])*blend)*scale;part.yaw+=(va[1]+(vb[1]-va[1])*blend)*scale;part.roll+=(va[2]+(vb[2]-va[2])*blend)*scale;break;
            }
        }
    }
}
