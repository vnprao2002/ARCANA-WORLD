package com.arcanaworld.magic;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class FieldPresenceTest {
    @Test void attemptsControlOnceWhileInsideAndAgainAfterLeaving(){
        var zone=new FieldPresence<String>();
        assertEquals(Set.of("first"),zone.update(Set.of("first")));
        assertEquals(Set.of("second"),zone.update(Set.of("first","second")));
        assertEquals(Set.of(),zone.update(Set.of("second")));
        assertEquals(Set.of("first"),zone.update(Set.of("first","second")));
        assertEquals(Set.of(),zone.update(Set.of()));
        assertEquals(Set.of("first","second"),zone.update(Set.of("first","second")));
    }

    @Test void separateZonesAndCallerMutationDoNotShareOccupancy(){
        var time=new FieldPresence<String>();
        var gravity=new FieldPresence<String>();
        var query=new HashSet<>(Set.of("mob"));
        time.update(query);
        query.clear();
        assertEquals(Set.of(),time.update(Set.of("mob")));
        assertEquals(Set.of("mob"),gravity.update(Set.of("mob")));
    }
}
