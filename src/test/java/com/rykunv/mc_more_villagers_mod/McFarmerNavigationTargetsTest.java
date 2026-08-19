package com.rykunv.mc_more_villagers_mod;

import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class McFarmerNavigationTargetsTest {
    @Test
    void routesTillingFromTheAirBlockAboveTheSoil() {
        assertEquals(List.of(new BlockPos(10, 65, 19), new BlockPos(11, 65, 20),
                        new BlockPos(10, 65, 21), new BlockPos(9, 65, 20)),
                McFarmerNavigationTargets.aroundWorkTarget(McFarmerFieldAction.TILL, new BlockPos(10, 64, 20)));
    }

    @Test
    void routesPlantingAndHarvestingFromAFreeNeighbourOfTheCrop() {
        BlockPos crop = new BlockPos(10, 65, 20);
        List<BlockPos> targets = McFarmerNavigationTargets.aroundWorkTarget(McFarmerFieldAction.HARVEST, crop);

        assertEquals(List.of(new BlockPos(10, 65, 19), new BlockPos(11, 65, 20),
                new BlockPos(10, 65, 21), new BlockPos(9, 65, 20)), targets);
        assertFalse(targets.contains(crop));
    }

    @Test
    void routesToTheAirLevelBesideTheComposter() {
        assertEquals(List.of(new BlockPos(3, 71, -5), new BlockPos(4, 71, -4),
                        new BlockPos(3, 71, -3), new BlockPos(2, 71, -4)),
                McFarmerNavigationTargets.aroundBlock(new BlockPos(3, 70, -4)));
    }
}
