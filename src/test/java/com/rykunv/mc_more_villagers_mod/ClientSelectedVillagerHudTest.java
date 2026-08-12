package com.rykunv.mc_more_villagers_mod;

import org.junit.jupiter.api.Test;

import net.minecraft.core.BlockPos;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ClientSelectedVillagerHudTest {
    @Test
    void formatsTheCompactVillagerInformationCard() {
        assertEquals("Информация о жителе", ClientSelectedVillagerHud.headerText());
        assertEquals("37 м. от вас", ClientSelectedVillagerHud.distanceText(37));
    }

    @Test
    void exposesOnlyTheSelectedVillagersBedInTheCurrentDimensionForAnOutline() {
        BlockPos home = new BlockPos(12, 64, -8);

        ClientSelectedVillagerHud.update(true, true, Optional.of(home));
        assertEquals(Optional.of(home), ClientSelectedVillagerHud.selectedBedForOutline());

        ClientSelectedVillagerHud.update(true, false, Optional.of(home));
        assertEquals(Optional.empty(), ClientSelectedVillagerHud.selectedBedForOutline());

        ClientSelectedVillagerHud.update(false, true, Optional.empty());
        assertEquals(Optional.empty(), ClientSelectedVillagerHud.selectedBedForOutline());
    }
}
