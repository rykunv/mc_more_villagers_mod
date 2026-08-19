package com.rykunv.mc_more_villagers_mod;

import net.minecraft.world.level.block.state.BlockState;

/** A pasture surface is intentionally material-agnostic: only standing room matters. */
public final class McShepherdPastureBlockEligibility {
    private McShepherdPastureBlockEligibility() {
    }

    public static boolean isEligible(BlockState ground, boolean firstBlockAboveIsAir, boolean secondBlockAboveIsAir) {
        return isEligible(!ground.isAir() && ground.getFluidState().isEmpty()
                        && ground.isCollisionShapeFullBlock(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, net.minecraft.core.BlockPos.ZERO),
                firstBlockAboveIsAir, secondBlockAboveIsAir);
    }

    static boolean isEligible(boolean isSolidSurface, boolean firstBlockAboveIsAir, boolean secondBlockAboveIsAir) {
        return isSolidSurface && firstBlockAboveIsAir && secondBlockAboveIsAir;
    }
}
