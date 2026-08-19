package com.rykunv.mc_more_villagers_mod;

import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class McVillagerWorkReservePoliciesTest {
    @Test
    void registersFarmerPolicyByProfessionIdAndLeavesUnknownProfessionWithoutRules() {
        assertInstanceOf(McFarmerWorkReservePolicy.class,
                McVillagerWorkReservePolicies.forProfession(ResourceLocation.withDefaultNamespace("farmer")).orElseThrow());
        assertTrue(McVillagerWorkReservePolicies.forProfession(ResourceLocation.withDefaultNamespace("mason")).isEmpty());
    }

    @Test
    void registersFishermanPolicyByProfessionId() {
        assertInstanceOf(McFisherWorkReservePolicy.class,
                McVillagerWorkReservePolicies.forProfession(ResourceLocation.withDefaultNamespace("fisherman")).orElseThrow());
    }
}
