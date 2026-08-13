package com.rykunv.mc_more_villagers_mod;

import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class McItemValueCatalogTest {
    @Test
    void allowsOnlyConfiguredProfessionToBuyAnEligibleItem() {
        ResourceLocation wheatSeeds = ResourceLocation.withDefaultNamespace("wheat_seeds");
        McItemValueCatalog catalog = new McItemValueCatalog(Map.of(
                wheatSeeds, McItemValueDefaults.forItem(wheatSeeds)
        ));

        assertTrue(catalog.canBuy(wheatSeeds, "farmer"));
        assertFalse(catalog.canBuy(wheatSeeds, "mason"));
        assertFalse(catalog.canBuy(ResourceLocation.withDefaultNamespace("command_block"), "farmer"));
    }
}
