package com.arcanaworld.presentation;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class AimFootprintTest {
    @Test void heldAimKeepsNamespacedSpellButCancelsWhenSchoolChanges(){
        assertTrue(AimFootprint.sameSchool("arcanaworld:fire_meteor_cataclysm","arcanaworld:fire"));
        assertTrue(AimFootprint.sameSchool("arcanaworld:fire_meteor_cataclysm","fire"));
        assertFalse(AimFootprint.sameSchool("arcanaworld:fire_meteor_cataclysm","water"));
        assertFalse(AimFootprint.sameSchool("other:fire_meteor_cataclysm","fire"));
        assertFalse(AimFootprint.sameSchool("arcanaworld:firebrand_sample","fire"));
        assertFalse(AimFootprint.sameSchool("arcanaworld:fire_meteor_cataclysm",""));
    }

    @Test void rectangularAreaKeepsActualWidthAndLength(){
        var edges=AimFootprint.outline("RECTANGLE_ZONE",0,8,4);
        assertFalse(edges.isEmpty());
        for(var edge:edges){
            assertTrue((Math.abs(edge.from().forward())==2&&Math.abs(edge.to().forward())==2)
                ||(Math.abs(edge.from().right())==4&&Math.abs(edge.to().right())==4));
        }
    }

    @Test void sphericalAimHintsShowBoundedHorizontalRimInsteadOfDome(){
        var sphere=AimFootprint.outline("SKYFALL",10,0,0);
        assertTrue(sphere.size()>=24&&sphere.size()<=96);
        assertTrue(sphere.stream().allMatch(m->Math.hypot(m.from().forward(),m.from().right())<=10.001));
        assertTrue(AimFootprint.outline("SINGLE",0,0,0).isEmpty());
    }
}
