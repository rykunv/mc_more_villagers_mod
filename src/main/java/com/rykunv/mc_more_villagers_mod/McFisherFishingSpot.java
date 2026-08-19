package com.rykunv.mc_more_villagers_mod;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

/** One explicitly selected water-source block used by a fisherman. */
public record McFisherFishingSpot(String dimensionId, BlockPos water) {
    public McFisherFishingSpot(ResourceKey<Level> dimension, BlockPos water) {
        this(dimension.location().toString(), water.immutable());
    }
    public boolean isIn(ResourceKey<Level> dimension) {
        return ResourceLocation.tryParse(dimensionId) != null && dimension.location().equals(ResourceLocation.tryParse(dimensionId));
    }
}
