package com.rykunv.mc_more_villagers_mod;

import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class McFarmerHarvestValidationTest {
    private static ResourceLocation block(String name) {
        return ResourceLocation.withDefaultNamespace(name);
    }

    @Test
    void acceptsOnlyTheMatureCropChosenForTheTask() {
        ResourceLocation wheat = block("wheat");

        assertTrue(McFarmerHarvestValidation.isExpectedMatureCrop(wheat, wheat, true));
        assertFalse(McFarmerHarvestValidation.isExpectedMatureCrop(wheat, block("carrots"), true));
        assertFalse(McFarmerHarvestValidation.isExpectedMatureCrop(wheat, wheat, false));
    }
}
