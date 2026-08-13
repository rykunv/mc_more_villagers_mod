package com.rykunv.mc_more_villagers_mod;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class VillagerAssignmentModeTest {
    @Test
    void togglesBetweenBedAndProfessionModes() {
        assertEquals(VillagerAssignmentMode.PROFESSION, VillagerAssignmentMode.BED.next());
        assertEquals(VillagerAssignmentMode.BED, VillagerAssignmentMode.PROFESSION.next());
    }
}
