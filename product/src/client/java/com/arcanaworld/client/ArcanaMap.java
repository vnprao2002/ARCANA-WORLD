package com.arcanaworld.client;

import java.util.Arrays;
import net.minecraft.block.MapColor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;

/** North-up surface map. Samples only client-loaded columns; no entity radar, scans or server requests. */
final class ArcanaMap {
    static final int SIZE=24, STRIDE=3, UNKNOWN=0xff171522;
    private final int[] cells=new int[SIZE*SIZE];
    private net.minecraft.client.world.ClientWorld world;
    private int next,originX,originZ;
    private long refreshed;
    void clear(){world=null;next=0;Arrays.fill(cells,UNKNOWN);}
    void tick(MinecraftClient client,long now,boolean needed){
        if(!needed||client.world==null||client.player==null)return;
        final int x=Math.floorDiv(client.player.getBlockX(),STRIDE)*STRIDE-SIZE/2*STRIDE;
        final int z=Math.floorDiv(client.player.getBlockZ(),STRIDE)*STRIDE-SIZE/2*STRIDE;
        if(world!=client.world){
            clear();world=client.world;originX=x;originZ=z;
        }
        if(next==0){
            if(now-refreshed<10&&originX==x&&originZ==z&&refreshed!=0)return;
            if(originX!=x||originZ!=z)Arrays.fill(cells,UNKNOWN);
            originX=x;originZ=z;
        }
        var pos=new BlockPos.Mutable();
        // Bounded per tick even when moving or when a map is first opened.
        for(int count=0;count<96&&next<cells.length;count++,next++){
            int bx=originX+next%SIZE*STRIDE,bz=originZ+next/SIZE*STRIDE;
            pos.set(bx,world.getBottomY(),bz);
            if(!world.getChunkManager().isChunkLoaded(bx>>4,bz>>4)){cells[next]=UNKNOWN;continue;}
            int top=world.getTopY(Heightmap.Type.WORLD_SURFACE,bx,bz)-1;
            if(top<world.getBottomY()){cells[next]=UNKNOWN;continue;}
            pos.setY(top);
            var block=world.getBlockState(pos);
            var color=block.getMapColor(world,pos);
            cells[next]=color==MapColor.CLEAR?UNKNOWN:0xff000000|color.color;
        }
        if(next==cells.length){next=0;refreshed=now;}
    }
    void render(DrawContext draw,MinecraftClient client,int left,int top,int scale){
        int span=SIZE*scale;
        ArcanaTheme.sprite(draw,"panel",left-3,top-3,span+6,span+6);
        for(int z=0;z<SIZE;z++){
            // Collapse equal runs to keep the overlay cheap.
            int x=0;
            while(x<SIZE){
                int color=cells[x+z*SIZE],end=x+1;
                while(end<SIZE&&cells[end+z*SIZE]==color)end++;
                draw.fill(left+x*scale,top+z*scale,left+end*scale,top+(z+1)*scale,color);x=end;
            }
        }
        if(client.player==null||client.world!=world)return;
        int cx=left+(int)((client.player.getX()-originX)/STRIDE*scale);
        int cy=top+(int)((client.player.getZ()-originZ)/STRIDE*scale);
        if(cx<left+2||cx>=left+span-2||cy<top+2||cy>=top+span-2)return;
        double angle=Math.toRadians(client.player.getYaw());
        draw.fill(cx-2,cy-2,cx+3,cy+3,0xff211a28);
        draw.fill(cx-1,cy-1,cx+2,cy+2,0xfff8e2a4);
        for(int i=2;i<=4;i++){
            int px=cx+(int)Math.round(-Math.sin(angle)*i),pz=cy+(int)Math.round(Math.cos(angle)*i);
            if(px>=left&&px<left+span&&pz>=top&&pz<top+span)draw.fill(px,pz,px+1,pz+1,0xfffff0ca);
        }
    }
}
