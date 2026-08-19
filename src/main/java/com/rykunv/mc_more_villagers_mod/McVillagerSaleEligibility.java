package com.rykunv.mc_more_villagers_mod;

/** Pure eligibility rule for one catalogued career-inventory item. */
public final class McVillagerSaleEligibility {
    private McVillagerSaleEligibility() {
    }

    public static boolean canSell(boolean hasCatalogPrice, boolean hasOwnState, int availableCount, McTradePrice price) {
        return hasCatalogPrice && price != null && availableCount >= price.bundleSize();
    }
}
