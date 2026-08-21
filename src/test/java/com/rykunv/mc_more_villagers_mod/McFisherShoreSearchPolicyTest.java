package com.rykunv.mc_more_villagers_mod;

import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class McFisherShoreSearchPolicyTest {
    @Test
    void searchesPastTheFourDirectlyAdjacentBlocksForAReachableShore() {
        BlockPos water = new BlockPos(10, 63, 10);

        assertTrue(McFisherShoreSearchPolicy.candidates(water).contains(new BlockPos(12, 63, 10)));
    }
}
