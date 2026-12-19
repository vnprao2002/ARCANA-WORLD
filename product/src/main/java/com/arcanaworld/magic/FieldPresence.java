package com.arcanaworld.magic;

import java.util.HashSet;
import java.util.Set;

/** One attempt per uninterrupted stay, not one attempt for the entire cast. */
final class FieldPresence<T> {
    private Set<T> previous=Set.of();

    Set<T> update(Set<T> inside){
        var entered=new HashSet<>(inside);
        entered.removeAll(previous);
        previous=Set.copyOf(inside);
        return entered;
    }
}
