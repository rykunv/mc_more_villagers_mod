package com.rykunv.mc_more_villagers_mod;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class VillagerAssignmentModeTest {
    @Test
    void cyclesThroughBedProfessionAndFarmerFieldModes() {
        assertEquals(VillagerAssignmentMode.PROFESSION, VillagerAssignmentMode.BED.next());
        assertEquals(VillagerAssignmentMode.FIELD, VillagerAssignmentMode.PROFESSION.next());
        assertEquals(VillagerAssignmentMode.BED, VillagerAssignmentMode.FIELD.next());
    }

    @Test
    void skipsFarmerFieldModeForOtherProfessions() {
        assertEquals(VillagerAssignmentMode.PROFESSION, VillagerAssignmentMode.BED.nextFor(false));
        assertEquals(VillagerAssignmentMode.BED, VillagerAssignmentMode.PROFESSION.nextFor(false));
    }

    @Test
    void cyclesPastureOnlyForShepherds() {
        assertEquals(VillagerAssignmentMode.PASTURE, VillagerAssignmentMode.PROFESSION.nextFor(false, true));
        assertEquals(VillagerAssignmentMode.BED, VillagerAssignmentMode.PASTURE.nextFor(false, true));
        assertEquals(VillagerAssignmentMode.BED, VillagerAssignmentMode.PROFESSION.nextFor(false, false));
    }
}
