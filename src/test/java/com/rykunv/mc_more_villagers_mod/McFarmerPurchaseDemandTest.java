package com.rykunv.mc_more_villagers_mod;

import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class McFarmerPurchaseDemandTest {
    private static final ResourceLocation WHEAT_SEEDS = ResourceLocation.withDefaultNamespace("wheat_seeds");

    @Test
    void requestsTheQuarterFieldSeedReserve() {
        McFarmerPurchaseDemand demand = McFarmerPurchaseDemand.forField(
                new McFarmerField(0, 8, 64, 64, 0, 8), WHEAT_SEEDS, 0, false, true);

        assertTrue(demand.needsHoe());
        assertEquals(WHEAT_SEEDS, demand.seedId());
        assertEquals(21, demand.seedDeficit());
    }

    @Test
    void limitsSeedReserveAndDoesNotRequestAlreadyStoredSeeds() {
        McFarmerField largeField = new McFarmerField(0, 31, 64, 64, 0, 31);

        assertEquals(64, McFarmerPurchaseDemand.forField(largeField, WHEAT_SEEDS, 0, true, false).seedDeficit());
        assertEquals(0, McFarmerPurchaseDemand.forField(largeField, WHEAT_SEEDS, 80, true, false).seedDeficit());
    }

    @Test
    void closesHoeDemandWhenAnyUsableHoeIsPresent() {
        McFarmerPurchaseDemand demand = McFarmerPurchaseDemand.forField(
                new McFarmerField(0, 2, 64, 64, 0, 2), WHEAT_SEEDS, 16, true, true);

        assertFalse(demand.needsHoe());
    }
}
