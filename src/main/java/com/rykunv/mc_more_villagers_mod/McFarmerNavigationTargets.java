package com.rykunv.mc_more_villagers_mod;

import net.minecraft.core.BlockPos;

import java.util.List;

/** Stable candidate standing positions next to a farmer's interaction target. */
public final class McFarmerNavigationTargets {
    private McFarmerNavigationTargets() {}

    public static List<BlockPos> aroundWorkTarget(McFarmerFieldAction action, BlockPos target) {
        return aroundAirBlock(action == McFarmerFieldAction.TILL ? target.above() : target);
    }

    /** Returns positions where a villager can stand beside a solid block such as a composter. */
    public static List<BlockPos> aroundBlock(BlockPos block) {
        return aroundAirBlock(block.above());
    }

    private static List<BlockPos> aroundAirBlock(BlockPos center) {
        return List.of(center.north(), center.east(), center.south(), center.west());
    }
}
