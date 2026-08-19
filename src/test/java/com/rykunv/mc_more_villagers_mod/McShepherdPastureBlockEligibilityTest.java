package com.rykunv.mc_more_villagers_mod;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class McShepherdPastureBlockEligibilityTest {
    @Test
    void acceptsAnySolidSurfaceWithTwoEmptyBlocksAbove() {
        assertTrue(McShepherdPastureBlockEligibility.isEligible(true, true, true));
        assertFalse(McShepherdPastureBlockEligibility.isEligible(false, true, true));
        assertFalse(McShepherdPastureBlockEligibility.isEligible(true, false, true));
    }
}
