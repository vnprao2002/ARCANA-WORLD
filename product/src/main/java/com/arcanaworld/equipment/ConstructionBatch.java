package com.arcanaworld.equipment;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.function.Predicate;

/** Non-world arithmetic and traversal for one linked Build Wand operation. */
public final class ConstructionBatch {
    public static final int MAX_PLACEMENTS=16, PLACEMENTS_PER_WEAR=4;
    public record Cell(int u,int v){}
    public record Wear(int damage,int carry){}
    private static final Cell ORIGIN=new Cell(0,0);
    private ConstructionBatch(){}

    /**
     * Return the matching connected supports, origin first. Row stops at a break; the plane never
     * walks through a hole into an isolated island. Authorization of destinations is separate.
     */
    public static List<Cell> plan(boolean plane,Predicate<Cell> matches){
        if(!plane){
            var out=new ArrayList<Cell>(MAX_PLACEMENTS);
            for(int u=0;u<MAX_PLACEMENTS;u++){
                var cell=new Cell(u,0);
                if(!matches.test(cell))break;
                out.add(cell);
            }
            return List.copyOf(out);
        }
        var out=new ArrayList<Cell>(MAX_PLACEMENTS);
        var next=new ArrayDeque<Cell>();
        var seen=new HashSet<Cell>();
        next.add(ORIGIN);seen.add(ORIGIN);
        while(!next.isEmpty()){
            var cell=next.removeFirst();
            if(!matches.test(cell))continue;
            out.add(cell);
            visit(next,seen,cell.u+1,cell.v);
            visit(next,seen,cell.u,cell.v+1);
            visit(next,seen,cell.u-1,cell.v);
            visit(next,seen,cell.u,cell.v-1);
        }
        return List.copyOf(out);
    }

    private static void visit(ArrayDeque<Cell> next,HashSet<Cell> seen,int u,int v){
        if(u< -1||u>2||v< -1||v>2)return;
        var cell=new Cell(u,v);
        if(seen.add(cell))next.addLast(cell);
    }

    /** At one durability no more placements are available, including a partial group of four. */
    public static int budget(int inventory,int durability,int carry){
        checkCarry(carry);
        if(inventory<0||durability<0)throw new IllegalArgumentException("Invalid placement budget");
        long affordable=Math.max(0,(durability-1L)*PLACEMENTS_PER_WEAR-carry);
        return (int)Math.min(Math.min(MAX_PLACEMENTS,inventory),affordable);
    }

    public static Wear wearAfter(int carry,int actual){
        checkCarry(carry);
        if(actual<0||actual>MAX_PLACEMENTS)throw new IllegalArgumentException("Invalid actual placements");
        int total=carry+actual;
        return new Wear(total/PLACEMENTS_PER_WEAR,total%PLACEMENTS_PER_WEAR);
    }

    private static void checkCarry(int carry){
        if(carry<0||carry>=PLACEMENTS_PER_WEAR)throw new IllegalArgumentException("Invalid fractional wear");
    }
}
