package com.rykunv.mc_more_villagers_mod;

import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class McFisherFishingVisualPolicyTest {
    @Test
    void showsTheLineOnlyForAnActiveFishingRod() {
        assertTrue(McFisherFishingVisualPolicy.shouldRender(ResourceLocation.withDefaultNamespace("fishing_rod")));
        assertFalse(McFisherFishingVisualPolicy.shouldRender(ResourceLocation.withDefaultNamespace("air")));
        assertFalse(McFisherFishingVisualPolicy.shouldRender(ResourceLocation.withDefaultNamespace("shears")));
    }
}
