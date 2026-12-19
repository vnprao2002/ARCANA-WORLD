package com.arcanaworld.magic.yinyang;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/** Per-cast recipient budget, independent of the currently leased slow. */
final class FieldAdmission<T> {
    enum Entry { FIRST, RETURNING, REJECTED }
    private final Set<T> admitted = new HashSet<>();
    private final int limit;
    FieldAdmission(int limit) {
        if (limit < 1) throw new IllegalArgumentException("Positive recipient budget required");
        this.limit = limit;
    }
    boolean canConsider(T key) {
        return admitted.contains(key) || admitted.size() < limit;
    }
    Entry enter(T key) {
        Objects.requireNonNull(key);
        if (admitted.contains(key)) return Entry.RETURNING;
        if (admitted.size() >= limit) return Entry.REJECTED;
        admitted.add(key);
        return Entry.FIRST;
    }
}
