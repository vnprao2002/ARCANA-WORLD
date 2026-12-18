package com.arcanaworld.client.vfx;

import com.arcanaworld.magic.MagicSchool;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/** Volumes in camera-relative coordinates. The attack boundary stays in the school renderer. */
final class UltimateForms {
    static void draw(BufferBuilder b,Matrix4f m,MagicSchool school,Vec3d center,double age,double t,boolean low,boolean child){
        double alpha=220*Math.min(1,(1-t)*4);
        int count=low?6:10;
        if(school==MagicSchool.FIRE&&child){
            for(int j=-1;j<=1;j++){
                double base=j*.73;
                frustum(b,m,center.add(0,base-.35,0),.7,.82-.18*j*j,1.13-.17*j*j,age*.17+j,.24,0xf6661b,alpha);
                frustum(b,m,center.add(0,base-.28,0),.59,1.12-.26*j*j,1.21-.35*j*j,age*.17+j,.16,0x542032,alpha);
            }
            return;
        }
        if(school==MagicSchool.WATER||school==MagicSchool.WIND){
            boolean sea=school==MagicSchool.WATER;
            int steps=low?16:32;
            for(int k=0;k<(sea?3:2);k++){
                for(int i=0;i<steps;i++){
                    double a=Math.TAU*i/steps+age*(sea?-.085:.12)+k*.4;
                    double z=a+Math.TAU/steps;
                    double r=sea?2.4+k*2.9:7-k*2.3;
                    var p=polar(center,a,r,sea?-.3:.8+k);
                    var q=polar(center,z,r,sea?-.3:.8+k);
                    double crest=sea?1.65:.76;
                    var u=polar(center,a,r+(sea?1.35:-.65),crest*(.69+.57*Math.sin(a*3+age*.37))+k*.62);
                    var v=polar(center,z,r+(sea?1.35:-.65),crest*(.69+.57*Math.sin(z*3+age*.37))+k*.62);
                    if(p.lengthSquared()<6||q.lengthSquared()<6)continue;
                    SpellMesh.kite(b,m,p,q,v,u,sea?(i%2==0?0x126293:0x1285ae):0x6de6d3,alpha*(sea?.56:.25));
                    SpellMesh.kite(b,m,u,v,v.lerp(q,.13),u.lerp(p,.13),sea?0xabfaff:0xb9ffcf,alpha*.78);
                }
            }
            return;
        }
        if(school!=MagicSchool.ICE&&school!=MagicSchool.PLANT&&school!=MagicSchool.EARTH)return;
        for(int i=0;i<count;i++){
            double a=i*Math.TAU/count;
            double grow=Math.min(1,Math.max(0,(age-i%3)*.19));
            var at=polar(center,a,school==MagicSchool.EARTH?2+8*t:5.5+i%3,school==MagicSchool.PLANT?0:-.84);
            if(at.lengthSquared()<10||grow==0)continue;
            if(school==MagicSchool.PLANT){
                double h=(3.4+i%3)*grow;
                frustum(b,m,at,h,.48,.22,a,0,0x69452c,alpha);
                for(int j=0;j<3;j++){
                    var canopy=at.add(0,h-.65+j*.73*grow,0);
                    frustum(b,m,canopy,.79*grow,(1.75-j*.46)*grow,(1.22-j*.43)*grow,a+j*.38,0,0x368453+j*0x17311a,alpha*.85);
                }
            }else if(school==MagicSchool.ICE){
                double h=(2.2+.66*(i%4))*grow;
                if(child)at=polar(at,a,t*2,3*Math.sin(t*Math.PI));
                frustum(b,m,at,h,.69,.38,a,.52,0x39ade7,alpha*.72);
                frustum(b,m,at.add(.52, h,0),1.21*grow,.38,.02,a,.16,0xc2ffff,alpha);
            }else{
                double h=(1.22+i%3*.47)*Math.sin(Math.PI*t);
                frustum(b,m,at,h,1.12,.95,a,.31,0x91664e,alpha);
                frustum(b,m,at.add(.31,h,0),.12,.95,.87,a,0,0xfdb571,alpha);
            }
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
