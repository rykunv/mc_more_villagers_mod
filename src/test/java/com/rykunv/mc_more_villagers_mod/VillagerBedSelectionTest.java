package com.rykunv.mc_more_villagers_mod;

import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class VillagerBedSelectionTest {
    @Test
    void selectingTheSameVillagerAgainCancelsTheSelection() {
        UUID villagerId = UUID.randomUUID();
        Optional<VillagerBedSelection> selected = VillagerBedSelection.select(Optional.empty(), villagerId, 100L);

        assertEquals(Optional.empty(), VillagerBedSelection.select(selected, villagerId, 101L));
    }

    @Test
    void expiresTheSelectionAfterThirtySeconds() {
        UUID villagerId = UUID.randomUUID();
        Optional<VillagerBedSelection> selected = VillagerBedSelection.select(Optional.empty(), villagerId, 100L);

        assertEquals(Optional.of(villagerId), VillagerBedSelection.activeVillager(selected, 699L));
        assertEquals(Optional.empty(), VillagerBedSelection.activeVillager(selected, 700L));
    }
}
