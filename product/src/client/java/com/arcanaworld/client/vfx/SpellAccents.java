package com.arcanaworld.client.vfx;

import com.arcanaworld.network.SpellVisualPayload;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/** Finishing strokes inside an existing authoritative impact lifetime; never fabricates a hit. */
final class SpellAccents {
    private SpellAccents(){}
    static void draw(BufferBuilder b,Matrix4f m,SpellVisualPayload p,Vec3d at,Vec3d forward,Vec3d side,double age,double t,double alpha,boolean low){
        if(low||p.phase()!=SpellVisualPayload.IMPACT||t>=1||p.dimensions().y<0)return;
        String id=p.skill().getPath();int split=id.indexOf('_');if(split<0)return;
        String school=id.substring(0,split);
        int color=switch(school){
            case "fire"->0xffad48;case "water"->0x62dbe8;case "ice"->0xc3edff;
            case "earth"->0xd2af72;case "wind"->0xa5e8cc;case "plant"->0x92d880;
            case "lightning"->0xb8caff;case "metal"->0xd3dce8;case "poison"->0xb6d56d;
            case "light"->0xffdf9e;case "shadow"->0xa18ada;case "sound"->0x7eddd6;
            case "blood"->0xee6581;case "gravity"->0xbba2ee;case "spatial"->0x80e4e4;
            case "chrono"->0xe5cc8a;case "chaos"->0xe795db;default->0xb9bcdd;
        };
        var up=forward.crossProduct(side).normalize();if(up.lengthSquared()==0)up=new Vec3d(0,1,0);
        double life=1-t,spread=.07+.46*(1-Math.pow(life,2));
        int count=school.equals("lightning")?5:school.equals("metal")?3:4;
        double seed=(p.instance().getLeastSignificantBits()&255)*.02454369;
        for(int i=0;i<count;i++){
            double angle=seed+i*Math.TAU/count;
            var radial=side.multiply(Math.cos(angle)).add(up.multiply(Math.sin(angle)));
            var center=at.add(radial.multiply(spread)).subtract(forward.multiply(.08*t));
            double length=(school.equals("ice")?.18:.11)*life;
            var tip=center.add(radial.multiply(length));
            var tangent=forward.crossProduct(radial).normalize().multiply(.024*life);
            if(school.equals("plant")||school.equals("water")||school.equals("blood"))
                center=center.add(0,.16*Math.sin(t*Math.PI)-.18*t*t,0);
            SpellMesh.kite(b,m,center.subtract(tangent),tip,center.add(tangent),center.subtract(radial.multiply(length*.55)),color,alpha*.57*life);
        }
    }
}
