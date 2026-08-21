package com.rykunv.mc_more_villagers_mod;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class McFisherFishingSpotRulesTest {
    @Test
    void acceptsOneDeepSourceWaterWithClearAirAbove() {
        assertTrue(McFisherFishingSpotRules.isAssignable(true, true, true));
    }

    @Test
    void rejectsFlowingWaterOrBlockedSpaceAbove() {
        assertFalse(McFisherFishingSpotRules.isAssignable(false, true, true));
        assertFalse(McFisherFishingSpotRules.isAssignable(true, false, true));
        assertFalse(McFisherFishingSpotRules.isAssignable(true, true, false));
    }
}
