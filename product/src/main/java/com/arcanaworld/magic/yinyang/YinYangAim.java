package com.arcanaworld.magic.yinyang;

import com.arcanaworld.magic.SpellProgram;
import java.util.Map;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public final class YinYangAim {
    private YinYangAim(){}
    public static boolean placed(YinYangRules.Skill s){return s.shape()==YinYangRules.Shape.PATCH||s.shape()==YinYangRules.Shape.WELL;}
    public static boolean zoneAvailable(World world,Vec3d point,YinYangRules.Skill skill){
        if(!placed(skill))return true;
        double r=skill.shape()==YinYangRules.Shape.WELL?skill.width()/2:Math.hypot(skill.width()/2,1.5);
        for(double x:new double[]{point.x-r,point.x+r})for(double z:new double[]{point.z-r,point.z+r}){
            var bottom=BlockPos.ofFloored(x,point.y,z);
            if(!world.isChunkLoaded(bottom)||!world.getWorldBorder().contains(bottom)||!world.isInBuildLimit(bottom)
                ||!world.isInBuildLimit(BlockPos.ofFloored(x,point.y+2.5,z)))return false;
        }
        return true;
    }
    public static SpellProgram program(YinYangRules.Skill s){
        String shape=switch(s.shape()){
            case PATCH->"RECTANGLE_ZONE"; case WELL->"ROOT_PATCH";
            case RETREAT,ADVANCE->"DASH";case CONE,BURST_CONE->"CONE";case CLEAVE,RAY->"RAY";
        };
        return new SpellProgram(s.id(),shape,Map.of("range",s.range(),"damage",s.damage(),"width",s.width(),
            "length",s.shape()==YinYangRules.Shape.PATCH?3d:s.range(),"height",2.5,
            "radius",s.shape()==YinYangRules.Shape.WELL?s.width()/2:0d,"angle",s.angle(),
            "max_targets",(double)Math.max(1,s.cap())));
    }
}
