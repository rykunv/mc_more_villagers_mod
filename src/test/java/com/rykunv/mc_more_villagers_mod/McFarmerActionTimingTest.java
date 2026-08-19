package com.rykunv.mc_more_villagers_mod;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class McFarmerActionTimingTest {
    @Test
    void scalesPlantAndHarvestTimingByVillagerLevel() {
        assertEquals(18, McFarmerActionTiming.plantTicks(1));
        assertEquals(28, McFarmerActionTiming.harvestTicks(1));
        assertEquals(14, McFarmerActionTiming.plantTicks(3));
        assertEquals(22, McFarmerActionTiming.harvestTicks(3));
        assertEquals(10, McFarmerActionTiming.plantTicks(5));
        assertEquals(16, McFarmerActionTiming.harvestTicks(5));
    }

    @Test
    void clampsOutOfRangeVillagerLevels() {
        assertEquals(18, McFarmerActionTiming.plantTicks(0));
        assertEquals(16, McFarmerActionTiming.harvestTicks(6));
    }
}
