package com.rykunv.mc_more_villagers_mod;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class McFarmerWorkStateTest {
    @Test
    void distinguishesWalkingStateFromPreparationDeadline() {
        assertEquals(true, new McFarmerWorkState(McFarmerFieldAction.TILL, BlockPos.ZERO, -51L,
                ResourceLocation.withDefaultNamespace("wheat")).isWalking());
        assertEquals(false, new McFarmerWorkState(McFarmerFieldAction.TILL, BlockPos.ZERO, 51L,
                ResourceLocation.withDefaultNamespace("wheat")).isWalking());
    }

    @Test
    void preservesTargetActionCropAndCompletionTimeInNbt() {
        McFarmerWorkState state = new McFarmerWorkState(McFarmerFieldAction.HARVEST, new BlockPos(14, 68, -7), 12345L,
                ResourceLocation.withDefaultNamespace("carrot"));

        assertEquals(state, McFarmerWorkState.fromNbt(state.serializeNBT()).orElseThrow());
    }
}
