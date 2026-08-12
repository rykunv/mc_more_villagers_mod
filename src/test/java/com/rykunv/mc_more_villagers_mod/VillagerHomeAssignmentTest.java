package com.rykunv.mc_more_villagers_mod;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VillagerHomeAssignmentTest {
    @Test
    void recognizesTheVillagersCurrentHomeInTheSameDimension() {
        BlockPos bed = new BlockPos(12, 64, -8);
        Optional<VillagerHomeAssignment.HomeReference> home = Optional.of(new VillagerHomeAssignment.HomeReference(ResourceLocation.fromNamespaceAndPath("minecraft", "overworld"), bed));

        assertTrue(VillagerHomeAssignment.isCurrentHomeReference(home, ResourceLocation.fromNamespaceAndPath("minecraft", "overworld"), bed));
    }

    @Test
    void doesNotReleaseAHomeWithTheSameCoordinatesInAnotherDimension() {
        BlockPos bed = new BlockPos(12, 64, -8);
        Optional<VillagerHomeAssignment.HomeReference> home = Optional.of(new VillagerHomeAssignment.HomeReference(ResourceLocation.fromNamespaceAndPath("minecraft", "the_nether"), bed));

        assertFalse(VillagerHomeAssignment.isCurrentHomeReference(home, ResourceLocation.fromNamespaceAndPath("minecraft", "overworld"), bed));
    }

    @Test
    void acceptsOnlyThePoiAtTheSelectedBedPosition() {
        BlockPos selectedBed = new BlockPos(12, 64, -8);

        assertTrue(VillagerHomeAssignment.isSelectedBedPoi(null, selectedBed, selectedBed));
        assertFalse(VillagerHomeAssignment.isSelectedBedPoi(null, selectedBed.offset(1, 0, 0), selectedBed));
    }

    @Test
    void recognizesTheOtherVillagerAsTheOwnerOfTheSelectedBed() {
        BlockPos selectedBed = new BlockPos(12, 64, -8);
        VillagerHomeAssignment.HomeReference home = new VillagerHomeAssignment.HomeReference(ResourceLocation.fromNamespaceAndPath("minecraft", "overworld"), selectedBed);

        assertTrue(VillagerHomeAssignment.ownsBed(home, ResourceLocation.fromNamespaceAndPath("minecraft", "overworld"), selectedBed));
    }
}
