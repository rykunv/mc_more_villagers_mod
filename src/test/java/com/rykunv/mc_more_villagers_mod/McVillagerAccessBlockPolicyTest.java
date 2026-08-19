package com.rykunv.mc_more_villagers_mod;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class McVillagerAccessBlockPolicyTest {
    @Test
    void opensOnlyClosedAccessBlocksThatAreActualPathNodes() {
        assertTrue(McVillagerAccessBlockPolicy.shouldOpen(true, true));
        assertFalse(McVillagerAccessBlockPolicy.shouldOpen(false, true));
        assertFalse(McVillagerAccessBlockPolicy.shouldOpen(true, false));
    }

    @Test
    void closesOnlyAfterPassageLeavesBothCurrentPathNodesAndNoOneElseUsesIt() {
        assertTrue(McVillagerAccessBlockPolicy.shouldClose(true, false, false));
        assertFalse(McVillagerAccessBlockPolicy.shouldClose(false, false, false));
        assertFalse(McVillagerAccessBlockPolicy.shouldClose(true, true, false));
        assertFalse(McVillagerAccessBlockPolicy.shouldClose(true, false, true));
    }
}
