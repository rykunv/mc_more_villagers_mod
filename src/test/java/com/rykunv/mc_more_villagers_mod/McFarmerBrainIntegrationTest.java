package com.rykunv.mc_more_villagers_mod;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

class McFarmerBrainIntegrationTest {
    @Test
    void installsForNewOrRebuiltBrainOnly() {
        assertTrue(McFarmerBrainIntegration.needsInstallation(false));
        assertFalse(McFarmerBrainIntegration.needsInstallation(true));
    }

    @Test
    void runsAfterVanillaWorkTargetWriters() {
        assertEquals(6, McFarmerBrainIntegration.farmerWorkPriority(5));
    }
}
