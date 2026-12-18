package com.arcanaworld.presentation;

import java.util.ArrayList;
import java.util.List;

/** Mod-only slots; vanilla footprints win when no safe layout fits. */
public record HudLayout(Box strip,int slot,Box cast,Box feedback) {
    public static final int GAP=2,HOTBAR_HALF=91,OFF_HAND_SPACE=30;
    public record Box(int x,int y,int width,int height){
        public static final Box NONE=new Box(0,0,0,0);
        public int right(){return x+width;}
        public int bottom(){return y+height;}
        public boolean present(){return width>0&&height>0;}
        public boolean overlaps(Box b){return present()&&b.present()&&x<b.right()&&right()>b.x&&y<b.bottom()&&bottom()>b.y;}
    }
    public int x(){return strip.x;}
    public int y(){return strip.y+2;}
    public int width(){return strip.width;}
    public int manaY(){return y()+slot+2;}
    public int castY(){return cast.bottom()-4;}

    public static HudLayout fit(int w,int h,boolean leftOff){
        return fit(w,h,leftOff,false,68,List.of());
    }
    public static HudLayout fit(int w,int h,boolean leftOff,boolean rightOff,int vanillaDepth,List<Box> obstacles){
        int cx=w/2,cy=h/2,left=cx-HOTBAR_HALF-(leftOff?OFF_HAND_SPACE:0)-3;
        int right=cx+HOTBAR_HALF+(rightOff?OFF_HAND_SPACE:0)+3;
        var reserved=new ArrayList<>(obstacles);
        reserved.add(new Box(left,Math.max(0,h-vanillaDepth),right-left,Math.min(vanillaDepth,h)));
        reserved.add(new Box(cx-12,cy-12,24,24));
        Box strip=Box.NONE;int side=0;
        // Prefer the left of the hotbar, then the right; shrink only if necessary.
        beside: for(int s=21;s>=16;s--){
            int span=5*s+11,high=s+9;
            for(int x:new int[]{left-span-2,right+2}){
                var b=new Box(x,h-high-4,span,high);
                if(clear(b,w,h,reserved)){strip=b;side=s;break beside;}
            }
        }
        if(!strip.present()){
            outer: for(int s=21;s>=16;s--){
                int span=5*s+11,high=s+9;
                for(int y=Math.min(21,Math.max(4,h-vanillaDepth-high-2));y>=4;y--){
                    for(int x:new int[]{8,w-span-8}){
                        var b=new Box(x,y,span,high);
                        if(clear(b,w,h,reserved)){strip=b;side=s;break outer;}
                    }
                }
                for(int y=22;y<=h-high-4;y+=2)for(int x:new int[]{8,w-span-8}){
                    var b=new Box(x,y,span,high);
                    if(clear(b,w,h,reserved)){strip=b;side=s;break outer;}
                }
            }
        }
        Box cast=Box.NONE;
        band: for(int y:new int[]{cy+15,cy-30,cy-50,3})for(int span:new int[]{144,110,82,72}){
            var b=new Box(cx-span/2,y,span,h<132?14:16);
            if(clear(b,w,h,reserved)&&!b.overlaps(strip)){cast=b;break band;}
        }
        Box feedback=Box.NONE;
        if(strip.present())for(int y:new int[]{strip.y-12,strip.bottom()+2}){
            var b=new Box(strip.x,y,strip.width,10);
            if(clear(b,w,h,reserved)&&!b.overlaps(cast)){feedback=b;break;}
        }
        return new HudLayout(strip,side,cast,feedback);
    }
    public static boolean clear(Box box,int w,int h,List<Box> reserved){
        return box.present()&&box.x>=3&&box.y>=3&&box.right()<=w-3&&box.bottom()<=h-3
            &&reserved.stream().noneMatch(box::overlaps);
    }
}
