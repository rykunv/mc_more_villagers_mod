package com.rykunv.mc_more_villagers_mod;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;

/** Uses collision, not the air flag: crops are not air but are passable for villagers. */
public final class McFarmerWalkability {
    private McFarmerWalkability() {}

    public static boolean isPassable(BlockGetter level, BlockPos position) {
        return isCollisionFree(level.getBlockState(position).getCollisionShape(level, position).isEmpty());
    }

    static boolean isCollisionFree(boolean collisionShapeIsEmpty) {
        return collisionShapeIsEmpty;
    }
}
