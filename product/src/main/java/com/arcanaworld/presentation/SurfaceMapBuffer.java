package com.arcanaworld.presentation;

import java.util.function.IntBinaryOperator;

/** A north-up map publishes its pixels and sample origin only after a complete sweep. */
public final class SurfaceMapBuffer {
    public static final int SIZE=24, STRIDE=3, UNKNOWN=0xff171522;
    private static final int BUDGET=96;
    private int[] shown=new int[SIZE*SIZE], pending=new int[SIZE*SIZE];
    private int next, shownX, shownZ, pendingX, pendingZ;
    private long refreshed;
    private boolean ready;

    public void clear(){ready=false;next=0;}
    public boolean ready(){return ready;}
    public int originX(){return shownX;}
    public int originZ(){return shownZ;}
    public int colorAt(int x,int z){return ready?shown[x+z*SIZE]:UNKNOWN;}

    public void sample(int originX,int originZ,long now,IntBinaryOperator colorAt){
        if(next==0){
            if(ready&&originX==shownX&&originZ==shownZ&&now-refreshed<10)return;
            pendingX=originX;pendingZ=originZ;
        }
        // Finish the same origin even when a player moves between ticks.
        for(int count=0;count<BUDGET&&next<pending.length;count++,next++)
            pending[next]=colorAt.applyAsInt(pendingX+next%SIZE*STRIDE,pendingZ+next/SIZE*STRIDE);
        if(next==pending.length){
            var previous=shown;
            shown=pending;pending=previous;
            shownX=pendingX;shownZ=pendingZ;
            refreshed=now;next=0;ready=true;
        }
    }
}
