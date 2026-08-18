package com.rykunv.mc_more_villagers_mod;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Shared rule for cells that a farmer can prepare and use as farmland. */
public final class McFarmerFieldBlockEligibility {
    private McFarmerFieldBlockEligibility() {
    }

    public static boolean isEligible(BlockState ground, boolean firstBlockAboveIsAir, boolean secondBlockAboveIsAir) {
        return isEligible(ground.is(Blocks.FARMLAND),
                ground.is(Blocks.DIRT) || ground.is(Blocks.GRASS_BLOCK) || ground.is(Blocks.DIRT_PATH) || ground.is(Blocks.COARSE_DIRT),
                firstBlockAboveIsAir, secondBlockAboveIsAir);
    }

    static boolean isEligible(boolean isFarmland, boolean isTillableWithHoe,
                              boolean firstBlockAboveIsAir, boolean secondBlockAboveIsAir) {
        return firstBlockAboveIsAir && secondBlockAboveIsAir && (isFarmland || isTillableWithHoe);
    }
}
