package com.arcanaworld.magic.yinyang;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static com.arcanaworld.magic.yinyang.FieldAdmission.Entry.*;
import static org.junit.jupiter.api.Assertions.*;

class FieldAdmissionTest {
    @Test void rotationCannotApplyAnEffectToAFifthRecipientOrHideAReturningOne() {
        var field = new FieldAdmission<String>(4);
        var first = List.of("a", "b", "c", "d");
        assertEquals(List.of(FIRST,FIRST,FIRST,FIRST), first.stream().map(field::enter).toList());
        // a has left; the closest candidate e must not occupy a position in the limited shortlist.
        assertEquals(List.of("b","c","d"), List.of("e","b","c","d").stream().filter(field::canConsider).limit(4).toList());
        assertEquals(REJECTED, field.enter("e"));
        var returning = List.of("e","b","c","d","a").stream().filter(field::canConsider).limit(4).toList();
        assertEquals(List.of("b","c","d","a"), returning);
        assertEquals(List.of(RETURNING,RETURNING,RETURNING,RETURNING), returning.stream().map(field::enter).toList());
    }

    @Test void newCastGetsIndependentBudgetAndRunningCastFillsOnlyRemainingSlots() {
        var original = new FieldAdmission<Integer>(4);
        assertEquals(FIRST, original.enter(1)); assertEquals(FIRST, original.enter(2));
        var shortlist = new ArrayList<>(List.of(3,4,5,1));
        shortlist.removeIf(x->!original.canConsider(x));
        assertEquals(List.of(FIRST,FIRST,REJECTED,RETURNING),shortlist.stream().map(original::enter).toList());
        var recast = new FieldAdmission<Integer>(4);
        assertEquals(FIRST,recast.enter(5));
    }
}
