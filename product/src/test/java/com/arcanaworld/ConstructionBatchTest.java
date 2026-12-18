package com.arcanaworld;

import com.arcanaworld.equipment.ConstructionBatch;
import com.arcanaworld.equipment.ConstructionBatch.Cell;
import java.util.HashSet;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ConstructionBatchTest {
    @Test void modesNeverExceedSixteenAndOriginIsAlwaysFirst(){
        var row=ConstructionBatch.plan(false,cell->true);
        var plane=ConstructionBatch.plan(true,cell->true);
        assertEquals(16,row.size());assertEquals(16,plane.size());
        assertEquals(new Cell(0,0),row.getFirst());assertEquals(new Cell(0,0),plane.getFirst());
        assertEquals(new Cell(15,0),row.getLast());
        assertEquals(16,new HashSet<>(plane).size());
        assertTrue(plane.stream().allMatch(c->c.u()>=-1&&c.u()<=2&&c.v()>=-1&&c.v()<=2));
    }
    @Test void traversalNeverJumpsAnUnloadedOrDifferentMaterialSupport(){
        assertEquals(List.of(new Cell(0,0),new Cell(1,0)),ConstructionBatch.plan(false,c->c.u()!=2));
        assertEquals(List.of(new Cell(0,0),new Cell(0,1)),
            ConstructionBatch.plan(true,c->c.equals(new Cell(0,0))||c.equals(new Cell(0,1))||c.equals(new Cell(2,2))));
        assertTrue(ConstructionBatch.plan(false,c->c.u()!=0).isEmpty());
        assertTrue(ConstructionBatch.plan(true,c->!c.equals(new Cell(0,0))).isEmpty());
    }
    @Test void actualSuccessesAccumulateAcrossCallsAndDoNotBreakWand(){
        var a=ConstructionBatch.wearAfter(0,3);
        assertEquals(new ConstructionBatch.Wear(0,3),a);
        assertEquals(new ConstructionBatch.Wear(0,3),ConstructionBatch.wearAfter(a.carry(),0));
        assertEquals(new ConstructionBatch.Wear(1,0),ConstructionBatch.wearAfter(a.carry(),1));
        assertEquals(new ConstructionBatch.Wear(4,3),ConstructionBatch.wearAfter(3,16));
        assertEquals(0,ConstructionBatch.budget(64,1,0));
        assertEquals(1,ConstructionBatch.budget(64,2,3));
        assertEquals(4,ConstructionBatch.budget(64,2,0));
    }
    @Test void stockAndHardCapAreBothEnforced(){
        assertEquals(0,ConstructionBatch.budget(0,750,0));
        assertEquals(3,ConstructionBatch.budget(3,750,0));
        assertEquals(16,ConstructionBatch.budget(750,750,0));
        assertEquals(16,ConstructionBatch.budget(64,Integer.MAX_VALUE,3));
        assertThrows(IllegalArgumentException.class,()->ConstructionBatch.budget(1,750,4));
        assertThrows(IllegalArgumentException.class,()->ConstructionBatch.wearAfter(0,17));
    }
}
