package com.rykunv.mc_more_villagers_mod;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class VillagerAssignmentModeStoreTest {
    @Test
    void remembersModePerPlayerAndDefaultsToBed() {
        VillagerAssignmentModeStore modes = new VillagerAssignmentModeStore();
        UUID player = UUID.randomUUID();

        assertEquals(VillagerAssignmentMode.BED, modes.modeFor(player));
        modes.setMode(player, VillagerAssignmentMode.PROFESSION);
        assertEquals(VillagerAssignmentMode.PROFESSION, modes.modeFor(player));
        modes.remove(player);
        assertEquals(VillagerAssignmentMode.BED, modes.modeFor(player));
    }
}
