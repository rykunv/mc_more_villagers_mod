package com.rykunv.mc_more_villagers_mod;

import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class McFisherWorkTickPolicyTest {
    @Test
    void runsOnlyForFishermanProfession() {
        assertTrue(McFisherWorkTickPolicy.shouldRun(ResourceLocation.withDefaultNamespace("fisherman")));
        assertFalse(McFisherWorkTickPolicy.shouldRun(ResourceLocation.withDefaultNamespace("farmer")));
        assertFalse(McFisherWorkTickPolicy.shouldRun(ResourceLocation.withDefaultNamespace("nitwit")));
    }
}
