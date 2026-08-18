package com.rykunv.mc_more_villagers_mod;

import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class McVillagerWorkReserveTest {
    @Test
    void reservesTheMostDurableHoeAndOnlyFieldSizedPartOfCropSeeds() {
        McFarmerWorkReservePolicy policy = new McFarmerWorkReservePolicy();
        McVillagerWorkReserve reserve = policy.reserve(List.of(
                new McVillagerWorkReserve.Stack(ironHoe(), 1, 2, true),
                new McVillagerWorkReserve.Stack(diamondHoe(), 1, 1561, true),
                new McVillagerWorkReserve.Stack(beetrootSeeds(), 40, 0, false)), 24);

        assertEquals(0, reserve.reservedInSlot(0));
        assertEquals(1, reserve.reservedInSlot(1));
        assertEquals(24, reserve.reservedInSlot(2));
        assertEquals(16, reserve.sellableInSlot(2));
    }

    @Test
    void reservesNoMoreSeedsThanTheFarmerActuallyHas() {
        McFarmerWorkReservePolicy policy = new McFarmerWorkReservePolicy();
        McVillagerWorkReserve reserve = policy.reserve(List.of(
                new McVillagerWorkReserve.Stack(carrot(), 7, 0, false)), 25);

        assertEquals(7, reserve.reservedInSlot(0));
        assertEquals(0, reserve.sellableInSlot(0));
    }

    private static ResourceLocation ironHoe() { return ResourceLocation.withDefaultNamespace("iron_hoe"); }
    private static ResourceLocation diamondHoe() { return ResourceLocation.withDefaultNamespace("diamond_hoe"); }
    private static ResourceLocation beetrootSeeds() { return ResourceLocation.withDefaultNamespace("beetroot_seeds"); }
    private static ResourceLocation carrot() { return ResourceLocation.withDefaultNamespace("carrot"); }
}
