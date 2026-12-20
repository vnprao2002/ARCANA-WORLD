package com.arcanaworld.client;

import com.arcanaworld.presentation.SurfaceMapBuffer;
import net.minecraft.block.MapColor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;

/** North-up surface map. Samples only client-loaded columns; no entity radar, scans or server requests. */
final class ArcanaMap {
    static final int SIZE=SurfaceMapBuffer.SIZE, STRIDE=SurfaceMapBuffer.STRIDE;
    private final SurfaceMapBuffer map=new SurfaceMapBuffer();
    private final BlockPos.Mutable samplePos=new BlockPos.Mutable();
    private ClientWorld world;

    void clear(){world=null;map.clear();}
    void tick(MinecraftClient client,long now,boolean needed){
        if(world!=client.world){clear();world=client.world;}
        if(!needed||world==null||client.player==null)return;
        final int x=Math.floorDiv(client.player.getBlockX(),STRIDE)*STRIDE-SIZE/2*STRIDE;
        final int z=Math.floorDiv(client.player.getBlockZ(),STRIDE)*STRIDE-SIZE/2*STRIDE;
        map.sample(x,z,now,this::sampleColor);
    }
    private int sampleColor(int x,int z){
        if(!world.getChunkManager().isChunkLoaded(x>>4,z>>4))return SurfaceMapBuffer.UNKNOWN;
        int top=world.getTopY(Heightmap.Type.WORLD_SURFACE,x,z)-1;
        if(top<world.getBottomY())return SurfaceMapBuffer.UNKNOWN;
        samplePos.set(x,top,z);
        var color=world.getBlockState(samplePos).getMapColor(world,samplePos);
        return color==MapColor.CLEAR?SurfaceMapBuffer.UNKNOWN:0xff000000|color.color;
    }
    void render(DrawContext draw,MinecraftClient client,int left,int top,int scale){
        int span=SIZE*scale;
        ArcanaTheme.sprite(draw,"panel",left-3,top-3,span+6,span+6);
        if(client.player==null||client.world!=world||!map.ready()){
            draw.fill(left,top,left+span,top+span,SurfaceMapBuffer.UNKNOWN);
            return;
        }
        for(int z=0;z<SIZE;z++){
            // Collapse equal runs to keep the overlay cheap.
            int x=0;
            while(x<SIZE){
                int color=map.colorAt(x,z),end=x+1;
                while(end<SIZE&&map.colorAt(end,z)==color)end++;
                draw.fill(left+x*scale,top+z*scale,left+end*scale,top+(z+1)*scale,color);x=end;
            }
        }
        int cx=left+(int)((client.player.getX()-map.originX())/STRIDE*scale);
        int cy=top+(int)((client.player.getZ()-map.originZ())/STRIDE*scale);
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
