package com.rykunv.mc_more_villagers_mod;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class McFarmerVanillaWorkPolicyTest {
    @Test
    void suppressesOnlyVanillaCropWorkForFarmerWithAssignedField() {
        assertTrue(McFarmerVanillaWorkPolicy.suppressVanillaCropWork(true));
        assertFalse(McFarmerVanillaWorkPolicy.suppressVanillaCropWork(false));
    }

    @Test
    void suppressesVanillaWorkOnlyWhileFieldActionIsPending() {
        assertTrue(McFarmerVanillaWorkPolicy.suppressVanillaWork(true));
        assertFalse(McFarmerVanillaWorkPolicy.suppressVanillaWork(false));
    }
}
