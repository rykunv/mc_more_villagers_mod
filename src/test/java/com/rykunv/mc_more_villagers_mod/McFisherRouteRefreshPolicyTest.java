package com.rykunv.mc_more_villagers_mod;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class McFisherRouteRefreshPolicyTest {
    @Test
    void refreshesTheRouteOnlyWhileTheFishermanIsWalkingToWater() {
        assertTrue(McFisherRouteRefreshPolicy.shouldRefresh(McFisherWorkState.Phase.WALKING));
        assertFalse(McFisherRouteRefreshPolicy.shouldRefresh(McFisherWorkState.Phase.CASTING));
    }
}
