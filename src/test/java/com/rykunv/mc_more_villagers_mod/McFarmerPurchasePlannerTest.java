package com.rykunv.mc_more_villagers_mod;

import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class McFarmerPurchasePlannerTest {
    @Test
    void exposesEveryAllowedHoeChoiceIncludingNetheriteForMaster() {
        assertEquals(List.of(
                ResourceLocation.withDefaultNamespace("wooden_hoe"),
                ResourceLocation.withDefaultNamespace("stone_hoe"),
                ResourceLocation.withDefaultNamespace("golden_hoe"),
                ResourceLocation.withDefaultNamespace("iron_hoe"),
                ResourceLocation.withDefaultNamespace("diamond_hoe"),
                ResourceLocation.withDefaultNamespace("netherite_hoe")),
                McFarmerPurchasePlanner.hoeChoices(5));
    }

    @Test
    void allowsEveryFarmerPlantingMaterialAndNetheriteHoeInTheCatalog() {
        assertTrue(McItemValueDefaults.forItem(ResourceLocation.withDefaultNamespace("carrot")).buyerProfessions().contains("farmer"));
        assertTrue(McItemValueDefaults.forItem(ResourceLocation.withDefaultNamespace("potato")).buyerProfessions().contains("farmer"));
        assertTrue(McItemValueDefaults.forItem(ResourceLocation.withDefaultNamespace("netherite_hoe")).buyerProfessions().contains("farmer"));
    }
}
