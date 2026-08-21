package com.rykunv.mc_more_villagers_mod;

import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class McFisherWorkReservePolicyTest {
    @Test
    void keepsExactlyOneUsableFishingRodOutOfSaleStock() {
        McFisherWorkReservePolicy policy = new McFisherWorkReservePolicy();
        McVillagerWorkReserve reserve = policy.reserve(new McVillagerWorkReserveContext(null, null, List.of(
                new McVillagerWorkReserve.Stack(ResourceLocation.withDefaultNamespace("fishing_rod"), 1, 1),
                new McVillagerWorkReserve.Stack(ResourceLocation.withDefaultNamespace("fishing_rod"), 1, 12),
                new McVillagerWorkReserve.Stack(ResourceLocation.withDefaultNamespace("cod"), 3, 0))));

        assertEquals(0, reserve.reservedInSlot(0));
        assertEquals(1, reserve.reservedInSlot(1));
        assertEquals(3, reserve.sellableInSlot(2));
    }
}
