package com.arcanaworld.client.vfx;

import com.arcanaworld.magic.MagicSchool;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/** Volumes in camera-relative coordinates. The attack boundary stays in the school renderer. */
final class UltimateForms {
    static void draw(BufferBuilder b,Matrix4f m,MagicSchool school,Vec3d center,double age,double t,boolean low,boolean child){
        double alpha=220*Math.min(1,(1-t)*4);
        if(school==MagicSchool.FIRE&&child){
            for(int j=-1;j<=1;j++){
                double base=j*.73;
                frustum(b,m,center.add(0,base-.35,0),.7,.82-.18*j*j,1.13-.17*j*j,age*.17+j,.24,0xf6661b,alpha);
                frustum(b,m,center.add(0,base-.28,0),.59,1.12-.26*j*j,1.21-.35*j*j,age*.17+j,.16,0x542032,alpha);
            }
            return;
        }
        if(school==MagicSchool.WATER){
            int steps=low?16:32;
            for(int k=0;k<3;k++){
                for(int i=0;i<steps;i++){
                    double a=Math.TAU*i/steps+age*-.085+k*.4;
                    double z=a+Math.TAU/steps;
                    double r=2.4+k*2.9;
                    var p=polar(center,a,r,-.3);
                    var q=polar(center,z,r,-.3);
                    double crest=1.65;
                    var u=polar(center,a,r+1.35,crest*(.69+.57*Math.sin(a*3+age*.37))+k*.62);
                    var v=polar(center,z,r+1.35,crest*(.69+.57*Math.sin(z*3+age*.37))+k*.62);
                    if(p.lengthSquared()<6||q.lengthSquared()<6)continue;
                    SpellMesh.kite(b,m,p,q,v,u,(i%2==0?0x126293:0x1285ae),alpha*.56);
                    SpellMesh.kite(b,m,u,v,v.lerp(q,.13),u.lerp(p,.13),0xabfaff,alpha*.78);
                }
            }
            return;
        }
    }
    private static Vec3d polar(Vec3d at,double angle,double r,double h){
        return at.add(Math.cos(angle)*r,h,Math.sin(angle)*r);
    }
    private static void frustum(BufferBuilder b,Matrix4f m,Vec3d base,double h,double r,double tip,double spin,double lean,int color,double alpha){
        var top=base.add(lean,h,0);
        for(int i=0;i<6;i++){
            double a=spin+i*Math.PI/3,z=a+Math.PI/3;
            var u=polar(top,a,tip,0);var v=polar(top,z,tip,0);
            SpellMesh.kite(b,m,polar(base,a,r,0),polar(base,z,r,0),v,u,SpellMesh.tint(color,.19*(1+Math.cos(a))),alpha);
            SpellMesh.kite(b,m,u,v,top,top,SpellMesh.tint(color,.41),alpha);
        }
    }
}
