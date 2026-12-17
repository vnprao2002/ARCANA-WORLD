package com.arcanaworld.training;

import java.util.Set;
import java.util.UUID;

/** Persisted in the SAME native player NBT write as inventory. */
public interface InventoryReceipts {
    Set<UUID> arcanaInventoryReceipts();
}
