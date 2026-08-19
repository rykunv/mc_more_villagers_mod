package com.rykunv.mc_more_villagers_mod;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;

/** Inclusive assigned volume for one shepherd. Capacity is based on usable surfaces in this volume. */
public record McShepherdPasture(int minX, int maxX, int minY, int maxY, int minZ, int maxZ) {
    public static final int MAX_SIDE_LENGTH = 32;
    public static final int MAX_SHEEP = 32;

    public static McShepherdPasture between(BlockPos first, BlockPos second) {
        return new McShepherdPasture(Math.min(first.getX(), second.getX()), Math.max(first.getX(), second.getX()),
                Math.min(first.getY(), second.getY()), Math.max(first.getY(), second.getY()),
                Math.min(first.getZ(), second.getZ()), Math.max(first.getZ(), second.getZ()));
    }

    public int width() { return maxX - minX + 1; }
    public int height() { return maxY - minY + 1; }
    public int length() { return maxZ - minZ + 1; }
    public boolean fitsMaximumSize() { return width() <= MAX_SIDE_LENGTH && length() <= MAX_SIDE_LENGTH; }
    public boolean contains(BlockPos pos) {
        return pos.getX() >= minX && pos.getX() <= maxX && pos.getY() >= minY && pos.getY() <= maxY
                && pos.getZ() >= minZ && pos.getZ() <= maxZ;
    }
    /** Animals stand in the air block above the selected pasture surface. */
    public boolean containsAnimalFeet(BlockPos feetPosition) {
        return contains(feetPosition) || contains(feetPosition.below());
    }
    public boolean intersects(McShepherdPasture other) {
        return minX <= other.maxX && maxX >= other.minX && minY <= other.maxY && maxY >= other.minY
                && minZ <= other.maxZ && maxZ >= other.minZ;
    }
    public AABB outlineBounds() { return new AABB(minX, minY, minZ, maxX + 1D, maxY + 1D, maxZ + 1D); }
    /** Includes the air block immediately above every selected pasture surface. */
    public AABB animalSearchBounds() { return new AABB(minX, minY, minZ, maxX + 1D, maxY + 2D, maxZ + 1D); }
    public static int capacityForEligibleBlocks(int eligibleBlocks) {
        return Math.min(MAX_SHEEP, Math.max(0, eligibleBlocks) / 4);
    }
}
