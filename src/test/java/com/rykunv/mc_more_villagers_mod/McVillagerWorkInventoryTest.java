package com.rykunv.mc_more_villagers_mod;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class McVillagerWorkInventoryTest {
    @Test
    void growsByOneRowAtEveryVillagerLevel() {
        assertEquals(9, McVillagerWorkInventory.slotsForLevel(1));
        assertEquals(18, McVillagerWorkInventory.slotsForLevel(2));
        assertEquals(27, McVillagerWorkInventory.slotsForLevel(3));
        assertEquals(36, McVillagerWorkInventory.slotsForLevel(4));
        assertEquals(45, McVillagerWorkInventory.slotsForLevel(5));
    }

    @Test
    void clampsInvalidLevelsToTheSupportedCareerRange() {
        assertEquals(9, McVillagerWorkInventory.slotsForLevel(0));
        assertEquals(45, McVillagerWorkInventory.slotsForLevel(99));
    }

    @Test
    void reservesFortyFiveSlotsForTheCareerInventory() {
        assertEquals(45, McVillagerWorkInventory.MAX_SLOTS);
    }

    @Test
    void startsCompactingAtTheFirstNewlyLockedSlot() {
        assertEquals(9, McVillagerWorkInventory.compactionSourceStart(1));
        assertEquals(36, McVillagerWorkInventory.compactionSourceStart(4));
    }
}
