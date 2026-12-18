package com.arcanaworld.mana;
/** File02 section4.1: additive reductions, clamped before ceiling. */
public final class ManaCost {
    private ManaCost() {}
    public static int effective(int base, double reduction) {
        if (base < 0 || !Double.isFinite(reduction)) throw new IllegalArgumentException("Invalid mana cost");
        int floor = Math.max(5, (int)Math.ceil(.60 * base));
        return Math.max(floor, (int)Math.ceil(base * (1 - Math.clamp(reduction, 0, .40))));
    }
}
