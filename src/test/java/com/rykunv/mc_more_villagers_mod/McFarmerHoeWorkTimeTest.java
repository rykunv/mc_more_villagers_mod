package com.rykunv.mc_more_villagers_mod;

import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class McFarmerHoeWorkTimeTest {
    @Test
    void usesVisibleTierBasedHoePreparationTimes() {
        assertEquals(44, McFarmerHoeWorkTime.delayTicks(ResourceLocation.withDefaultNamespace("wooden_hoe")));
        assertEquals(32, McFarmerHoeWorkTime.delayTicks(ResourceLocation.withDefaultNamespace("iron_hoe")));
        assertEquals(20, McFarmerHoeWorkTime.delayTicks(ResourceLocation.withDefaultNamespace("netherite_hoe")));
        assertEquals(44, McFarmerHoeWorkTime.delayTicks(ResourceLocation.withDefaultNamespace("modded_hoe")));
    }
}
