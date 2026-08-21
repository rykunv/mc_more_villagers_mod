package com.rykunv.mc_more_villagers_mod;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class McFisherSelectionRaycastPolicyTest {
    @Test
    void includesFluidsOnlyWhenSelectingFishingWater() {
        assertTrue(McFisherSelectionRaycastPolicy.includeFluids(VillagerAssignmentMode.FISHING));
        assertFalse(McFisherSelectionRaycastPolicy.includeFluids(VillagerAssignmentMode.BED));
        assertFalse(McFisherSelectionRaycastPolicy.includeFluids(VillagerAssignmentMode.FIELD));
    }
}
