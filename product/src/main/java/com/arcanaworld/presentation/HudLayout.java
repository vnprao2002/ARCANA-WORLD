package com.arcanaworld.presentation;

/** Scaled-pixel geometry, independent of Minecraft rendering and resolution. */
public record HudLayout(int x,int y,int slot,int width,int manaY,int castY) {
    public static final int GAP=2, HOTBAR_HALF=91, OFF_HAND_SPACE=30;
    public static HudLayout fit(int width,int height,boolean offHandLeft){
        int edge=width/2-HOTBAR_HALF-(offHandLeft?OFF_HAND_SPACE:0)-8;
        int available=edge-8;
        int slot=Math.clamp((available-3*GAP)/4,16,21);
        int span=4*slot+3*GAP;
        // At high GUI scale, move to a separate band above vanilla armor/air/mount rows.
        boolean beside=available>=span;
        int x=beside?edge-span:8;
        int y=beside?height-slot-9:height-slot-78;
        y=Math.max(2,y);
        int cast=Math.min(height-65,height/2+27);
        return new HudLayout(x,y,slot,span,y+slot+2,Math.max(0,cast));
    }
}
