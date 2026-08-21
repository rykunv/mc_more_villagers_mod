package com.rykunv.mc_more_villagers_mod;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class McVillagerWorkSuppressionPolicyTest {
    @Test
    void suppressesVanillaWorkWhileAnyModCareerActionIsPending() {
        assertTrue(McVillagerWorkSuppressionPolicy.shouldSuppress(true, false, false));
        assertTrue(McVillagerWorkSuppressionPolicy.shouldSuppress(false, true, false));
        assertTrue(McVillagerWorkSuppressionPolicy.shouldSuppress(false, false, true));
        assertFalse(McVillagerWorkSuppressionPolicy.shouldSuppress(false, false, false));
    }
}
