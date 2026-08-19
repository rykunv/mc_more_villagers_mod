package com.rykunv.mc_more_villagers_mod;

/** Keeps a purchase order unavailable until both its input and villager storage are valid. */
public final class McVillagerPurchaseTradeGuard {
    private McVillagerPurchaseTradeGuard() {
    }

    public static boolean canComplete(boolean exactInput, boolean hasStorageSpace) {
        return exactInput && hasStorageSpace;
    }
}
