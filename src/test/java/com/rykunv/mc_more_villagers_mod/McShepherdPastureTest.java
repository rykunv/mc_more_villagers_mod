package com.rykunv.mc_more_villagers_mod;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class McShepherdPastureTest {
    @Test
    void normalizesCornersAndContainsEveryBlockInTheVolume() {
        McShepherdPasture pasture = McShepherdPasture.between(new BlockPos(8, 72, -3), new BlockPos(2, 69, 5));
        assertEquals(2, pasture.minX());
        assertEquals(72, pasture.maxY());
        assertTrue(pasture.contains(new BlockPos(4, 70, 0)));
        assertFalse(pasture.contains(new BlockPos(1, 70, 0)));
    }

    @Test
    void includesAnimalStandingAboveAnAssignedPastureBlock() {
        McShepherdPasture pasture = McShepherdPasture.between(new BlockPos(4, 64, 8), new BlockPos(6, 64, 10));

        assertTrue(pasture.containsAnimalFeet(new BlockPos(5, 65, 9)));
        assertFalse(pasture.containsAnimalFeet(new BlockPos(5, 66, 9)));
        assertEquals(new AABB(4, 64, 8, 7, 66, 11), pasture.animalSearchBounds());
    }

    @Test
    void capacityUsesEverySuitableSurfaceAndHasHardLimit() {
        assertEquals(0, McShepherdPasture.capacityForEligibleBlocks(3));
        assertEquals(1, McShepherdPasture.capacityForEligibleBlocks(4));
        assertEquals(32, McShepherdPasture.capacityForEligibleBlocks(999));
    }

    @Test
    void rejectsOversizedHorizontalPastureAndDetectsOverlap() {
        McShepherdPasture valid = McShepherdPasture.between(BlockPos.ZERO, new BlockPos(31, 20, 31));
        McShepherdPasture tooWide = McShepherdPasture.between(BlockPos.ZERO, new BlockPos(32, 20, 31));
        assertTrue(valid.fitsMaximumSize());
        assertFalse(tooWide.fitsMaximumSize());
        assertTrue(valid.intersects(McShepherdPasture.between(new BlockPos(30, 0, 0), new BlockPos(35, 10, 3))));
    }
}
