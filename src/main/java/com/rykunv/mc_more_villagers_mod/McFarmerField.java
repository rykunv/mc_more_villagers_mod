package com.rykunv.mc_more_villagers_mod;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;

/** Inclusive three-dimensional bounds of one farmer's assigned field. */
public record McFarmerField(int minX, int maxX, int minY, int maxY, int minZ, int maxZ) {
    public static final int MAX_SIDE_LENGTH = 32;

    public static McFarmerField between(BlockPos firstCorner, BlockPos secondCorner) {
        return new McFarmerField(Math.min(firstCorner.getX(), secondCorner.getX()),
                Math.max(firstCorner.getX(), secondCorner.getX()), Math.min(firstCorner.getY(), secondCorner.getY()),
                Math.max(firstCorner.getY(), secondCorner.getY()), Math.min(firstCorner.getZ(), secondCorner.getZ()),
                Math.max(firstCorner.getZ(), secondCorner.getZ()));
    }

    public int width() { return maxX - minX + 1; }
    public int height() { return maxY - minY + 1; }
    public int length() { return maxZ - minZ + 1; }
    public boolean contains(BlockPos pos) {
        return pos.getX() >= minX && pos.getX() <= maxX
                && pos.getY() >= minY && pos.getY() <= maxY
                && pos.getZ() >= minZ && pos.getZ() <= maxZ;
    }
    /** The field is selected by soil blocks, while a crop itself occupies the block above. */
    public boolean allowsCropAt(BlockPos cropPos) { return contains(cropPos.below()); }
    public AABB outlineBounds() { return new AABB(minX, minY, minZ, maxX + 1.0D, maxY + 1.0D, maxZ + 1.0D); }
    public boolean fitsMaximumSize() { return width() <= MAX_SIDE_LENGTH && length() <= MAX_SIDE_LENGTH; }
    public boolean intersects(McFarmerField other) {
        return minX <= other.maxX && maxX >= other.minX
                && minY <= other.maxY && maxY >= other.minY
                && minZ <= other.maxZ && maxZ >= other.minZ;
    }
}
