package com.rykunv.mc_more_villagers_mod;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class McFarmerWorkContinuationPolicyTest {
    @Test
    void continuesTheFieldSessionAfterARealAction() {
        assertTrue(McFarmerWorkContinuationPolicy.shouldSelectNextImmediately(McFarmerFieldAction.TILL));
        assertTrue(McFarmerWorkContinuationPolicy.shouldSelectNextImmediately(McFarmerFieldAction.PLANT));
        assertTrue(McFarmerWorkContinuationPolicy.shouldSelectNextImmediately(McFarmerFieldAction.HARVEST));
        assertFalse(McFarmerWorkContinuationPolicy.shouldSelectNextImmediately(McFarmerFieldAction.NONE));
    }
}
