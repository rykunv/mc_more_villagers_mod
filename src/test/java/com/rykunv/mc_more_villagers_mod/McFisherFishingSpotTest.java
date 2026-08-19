package com.rykunv.mc_more_villagers_mod;

import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class McFisherFishingSpotTest {
    @Test
    void storesDimensionAndWaterBlock() {
        McFisherFishingSpot spot = new McFisherFishingSpot("minecraft:overworld", new BlockPos(12, 63, -8));

        assertEquals("minecraft:overworld", spot.dimensionId());
        assertEquals(new BlockPos(12, 63, -8), spot.water());
    }
}
