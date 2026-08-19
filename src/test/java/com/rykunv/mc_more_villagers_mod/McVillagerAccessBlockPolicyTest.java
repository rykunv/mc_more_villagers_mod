package com.rykunv.mc_more_villagers_mod;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class McVillagerAccessBlockPolicyTest {
    @Test
    void opensOnlyClosedWoodenAccessBlocksOnTheWay() {
        assertTrue(McVillagerAccessBlockPolicy.shouldOpen(true, true, true, true));
        assertFalse(McVillagerAccessBlockPolicy.shouldOpen(false, true, true, true));
        assertFalse(McVillagerAccessBlockPolicy.shouldOpen(true, false, true, true));
        assertFalse(McVillagerAccessBlockPolicy.shouldOpen(true, true, false, true));
    }

    @Test
    void closesOnlyAfterTheOwnerAndFollowersHavePassed() {
        assertTrue(McVillagerAccessBlockPolicy.shouldClose(true, true, true));
        assertFalse(McVillagerAccessBlockPolicy.shouldClose(false, true, true));
        assertFalse(McVillagerAccessBlockPolicy.shouldClose(true, false, true));
        assertFalse(McVillagerAccessBlockPolicy.shouldClose(true, true, false));
    }
}
