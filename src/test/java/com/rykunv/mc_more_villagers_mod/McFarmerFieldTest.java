package com.rykunv.mc_more_villagers_mod;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class McFarmerFieldTest {
    @Test
    void containsOnlyPositionsInsideAllThreeSelectedDimensions() {
        McFarmerField field = new McFarmerField(4, 6, 62, 63, -2, 1);

        assertTrue(field.contains(new BlockPos(5, 63, 0)));
        assertFalse(field.contains(new BlockPos(5, 64, 0)));
        assertFalse(field.contains(new BlockPos(7, 63, 0)));
    }

    @Test
    void allowsCropDirectlyAboveSelectedSoil() {
        McFarmerField field = new McFarmerField(4, 6, 62, 63, -2, 1);

        assertTrue(field.allowsCropAt(new BlockPos(5, 64, 0)));
        assertFalse(field.allowsCropAt(new BlockPos(5, 65, 0)));
    }
    @Test
    void createsAThreeDimensionalFieldFromTwoCorners() {
        McFarmerField field = McFarmerField.between(new BlockPos(8, 64, 3), new BlockPos(5, 89, 6));

        assertEquals(5, field.minX());
        assertEquals(8, field.maxX());
        assertEquals(64, field.minY());
        assertEquals(89, field.maxY());
        assertEquals(3, field.minZ());
        assertEquals(6, field.maxZ());
        assertEquals(4, field.width());
        assertEquals(26, field.height());
        assertEquals(4, field.length());
    }

    @Test
    void rejectsAFieldWiderThanThirtyTwoBlocks() {
        McFarmerField field = McFarmerField.between(BlockPos.ZERO, new BlockPos(32, 100, 0));

        assertFalse(field.fitsMaximumSize());
    }

    @Test
    void createsAFullHeightOutlineForTheSelectedVolume() {
        McFarmerField field = McFarmerField.between(new BlockPos(4, 10, 8), new BlockPos(6, 11, 10));

        assertEquals(new AABB(4, 10, 8, 7, 12, 11), field.outlineBounds());
    }

    @Test
    void treatsOnlySharedThreeDimensionalBlocksAsAnIntersection() {
        McFarmerField first = McFarmerField.between(BlockPos.ZERO, new BlockPos(2, 0, 2));
        McFarmerField second = McFarmerField.between(new BlockPos(2, 100, 2), new BlockPos(4, 100, 4));
        McFarmerField overlapping = McFarmerField.between(new BlockPos(2, 0, 2), new BlockPos(4, 1, 4));

        assertFalse(first.intersects(second));
        assertTrue(first.intersects(overlapping));
    }
}
