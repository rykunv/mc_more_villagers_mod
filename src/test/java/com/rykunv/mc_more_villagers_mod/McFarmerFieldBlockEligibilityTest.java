package com.rykunv.mc_more_villagers_mod;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class McFarmerFieldBlockEligibilityTest {
    @Test
    void acceptsFarmlandAndHoeTillableGroundOnlyWithTwoAirBlocksAbove() {
        assertTrue(McFarmerFieldBlockEligibility.isEligible(true, false, true, true));
        assertTrue(McFarmerFieldBlockEligibility.isEligible(false, true, true, true));
        assertFalse(McFarmerFieldBlockEligibility.isEligible(false, false, true, true));
        assertFalse(McFarmerFieldBlockEligibility.isEligible(false, true, false, true));
        assertFalse(McFarmerFieldBlockEligibility.isEligible(false, true, true, false));
    }
}
