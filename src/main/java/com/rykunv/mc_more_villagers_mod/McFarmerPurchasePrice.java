package com.rykunv.mc_more_villagers_mod;

/** Converts the shared catalog price into a purchase price that respects a farmer's demand limit. */
public final class McFarmerPurchasePrice {
    private McFarmerPurchasePrice() {}

    public static McTradePrice forOrder(McVillagerPurchaseOrder order, McTradePrice configuredPrice) {
        if (!order.hoe()) return configuredPrice;
        return new McTradePrice(1, (configuredPrice.emeraldPrice() + configuredPrice.bundleSize() - 1) / configuredPrice.bundleSize());
    }
}
