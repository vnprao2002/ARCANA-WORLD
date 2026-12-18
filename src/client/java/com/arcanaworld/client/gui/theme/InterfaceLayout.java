package com.arcanaworld.client.gui.theme;

/** Pure layout arithmetic, independent of GUI scale and framebuffer resolution. */
public record InterfaceLayout(int x,int y,int width,int height,int bodyY,int rows) {
    public static InterfaceLayout fit(int viewportWidth,int viewportHeight){
        int w=Math.max(0,Math.min(320,viewportWidth-16)),h=Math.max(0,Math.min(200,viewportHeight-16));
        return new InterfaceLayout((viewportWidth-w)/2,(viewportHeight-h)/2,w,h,(viewportHeight-h)/2+64,Math.max(0,(h-100)/24));
    }
}
