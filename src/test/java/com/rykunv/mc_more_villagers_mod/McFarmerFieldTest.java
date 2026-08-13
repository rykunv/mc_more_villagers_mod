package com.rykunv.mc_more_villagers_mod;

import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class McFarmerFieldTest {
    @Test
    void createsAnXZFieldEvenWhenCornersHaveDifferentHeights() {
        McFarmerField field = McFarmerField.between(new BlockPos(8, 64, 3), new BlockPos(5, 89, 6));

        assertEquals(5, field.minX());
        assertEquals(8, field.maxX());
        assertEquals(3, field.minZ());
        assertEquals(6, field.maxZ());
        assertEquals(4, field.width());
        assertEquals(4, field.length());
    }

    @Test
    void rejectsAFieldWiderThanThirtyTwoBlocks() {
        McFarmerField field = McFarmerField.between(BlockPos.ZERO, new BlockPos(32, 100, 0));

        assertFalse(field.fitsMaximumSize());
    }

    @Test
    void treatsSharedCellsAsAnIntersection() {
        McFarmerField first = McFarmerField.between(BlockPos.ZERO, new BlockPos(2, 0, 2));
        McFarmerField second = McFarmerField.between(new BlockPos(2, 100, 2), new BlockPos(4, 100, 4));

        assertTrue(first.intersects(second));
    }
}
