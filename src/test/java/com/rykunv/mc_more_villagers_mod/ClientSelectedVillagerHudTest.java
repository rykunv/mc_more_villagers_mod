package com.rykunv.mc_more_villagers_mod;

import org.junit.jupiter.api.Test;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ClientSelectedVillagerHudTest {
    @Test
    void formatsTheCompactVillagerInformationCard() {
        assertEquals("Информация о жителе", ClientSelectedVillagerHud.headerText());
        assertEquals("37 м. от вас", ClientSelectedVillagerHud.distanceText(37));
    }

    @Test
    void usesTheCustomVillagerNameAsTheHudTitleWhenPresent() {
        assertEquals("Житель", ClientSelectedVillagerHud.villagerTitle(""));
        assertEquals("Григорий", ClientSelectedVillagerHud.villagerTitle("Григорий"));
    }

    @Test
    void formatsCurrentFarmerCropForTheHud() {
        assertEquals("Культура: пшеница", ClientSelectedVillagerHud.cropText("пшеница"));
        assertEquals("Культура: не выбрана", ClientSelectedVillagerHud.cropText(""));
    }

    @Test
    void formatsOneLineTargetTextForEachAssignmentMode() {
        assertEquals("Кровать · 37 м. от вас", ClientSelectedVillagerHud.compactTargetText(VillagerAssignmentMode.BED, 37));
        assertEquals("Работа · 37 м. от вас", ClientSelectedVillagerHud.compactTargetText(VillagerAssignmentMode.PROFESSION, 37));
        assertEquals("Поле · 37 м. от вас", ClientSelectedVillagerHud.compactTargetText(VillagerAssignmentMode.FIELD, 37));
    }

    @Test
    void exposesOnlyTheSelectedVillagersBedInTheCurrentDimensionForDirection() {
        BlockPos home = new BlockPos(12, 64, -8);

        ClientSelectedVillagerHud.update(true, true, Optional.of(home));
        assertEquals(Optional.of(home), ClientSelectedVillagerHud.selectedBedForDirection());

        ClientSelectedVillagerHud.update(true, false, Optional.of(home));
        assertEquals(Optional.empty(), ClientSelectedVillagerHud.selectedBedForDirection());

        ClientSelectedVillagerHud.update(false, true, Optional.empty());
        assertEquals(Optional.empty(), ClientSelectedVillagerHud.selectedBedForDirection());
    }

    @Test
    void calculatesTheHudArrowRotationFromThePlayersHorizontalFacing() {
        Vec3 playerPosition = new Vec3(0.5D, 64.0D, 0.5D);

        assertEquals(0.0F, BedHudDirection.rotationDegrees(playerPosition, 0.0F, new BlockPos(0, 64, 10)));
        assertEquals(-90.0F, BedHudDirection.rotationDegrees(playerPosition, 0.0F, new BlockPos(10, 64, 0)));
        assertEquals(20.0F, BedHudDirection.normalizeDegrees(380.0F));
    }
}
