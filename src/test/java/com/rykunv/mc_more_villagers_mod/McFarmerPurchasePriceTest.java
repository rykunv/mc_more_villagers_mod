package com.rykunv.mc_more_villagers_mod;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class McFarmerPurchasePriceTest {
    @Test
    void normalizesToolOrdersToExactlyOneHoe() {
        assertEquals(new McTradePrice(1, 4),
                McFarmerPurchasePrice.forOrder(new McVillagerPurchaseOrder(
                        net.minecraft.resources.ResourceLocation.withDefaultNamespace("iron_hoe"), 1, true),
                        new McTradePrice(2, 7)));
    }

    @Test
    void keepsConfiguredSeedBundlesUntouched() {
        assertEquals(new McTradePrice(8, 3),
                McFarmerPurchasePrice.forOrder(new McVillagerPurchaseOrder(
                        net.minecraft.resources.ResourceLocation.withDefaultNamespace("wheat_seeds"), 2, false),
                        new McTradePrice(8, 3)));
    }
}
