package com.rykunv.mc_more_villagers_mod;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class McFarmerToolSlotPolicyTest {
    @Test
    void acceptsOnlyOneWorkingHoeOutsideTheCropGrid() {
        assertTrue(McFarmerToolSlotPolicy.canStore(true));
        assertFalse(McFarmerToolSlotPolicy.canStore(false));
    }
}
