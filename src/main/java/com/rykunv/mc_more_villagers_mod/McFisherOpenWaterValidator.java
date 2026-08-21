package com.rykunv.mc_more_villagers_mod;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;

/** Fishing spot check: a source-water block with two clear blocks above it. */
public final class McFisherOpenWaterValidator {
    private McFisherOpenWaterValidator() {}
    public static boolean isOpenWater(ServerLevel level, BlockPos water) {
        if (!level.hasChunkAt(water)) return false;
        return McFisherFishingSpotRules.isAssignable(
                level.getFluidState(water).is(FluidTags.WATER) && level.getFluidState(water).isSource(),
                level.getBlockState(water.above()).isAir(),
                level.getBlockState(water.above(2)).isAir());
    }
}
