package com.rykunv.mc_more_villagers_mod;

import net.minecraft.core.BlockPos;

/** Inclusive horizontal bounds of one farmer's field; terrain height is intentionally not stored. */
public record McFarmerField(int minX, int maxX, int minZ, int maxZ) {
    public static final int MAX_SIDE_LENGTH = 32;

    public static McFarmerField between(BlockPos firstCorner, BlockPos secondCorner) {
        return new McFarmerField(Math.min(firstCorner.getX(), secondCorner.getX()),
                Math.max(firstCorner.getX(), secondCorner.getX()), Math.min(firstCorner.getZ(), secondCorner.getZ()),
                Math.max(firstCorner.getZ(), secondCorner.getZ()));
    }

    public int width() { return maxX - minX + 1; }
    public int length() { return maxZ - minZ + 1; }
    public boolean fitsMaximumSize() { return width() <= MAX_SIDE_LENGTH && length() <= MAX_SIDE_LENGTH; }
    public boolean intersects(McFarmerField other) {
        return minX <= other.maxX && maxX >= other.minX && minZ <= other.maxZ && maxZ >= other.minZ;
    }
}
