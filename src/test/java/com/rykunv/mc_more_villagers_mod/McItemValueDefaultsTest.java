package com.rykunv.mc_more_villagers_mod;

import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class McItemValueDefaultsTest {
    @Test
    void givesFarmerInputsAndToolsAnExplicitStartingValue() {
        McItemValue wheatSeeds = McItemValueDefaults.forItem(ResourceLocation.withDefaultNamespace("wheat_seeds"));
        McItemValue ironHoe = McItemValueDefaults.forItem(ResourceLocation.withDefaultNamespace("iron_hoe"));

        assertEquals(63, wheatSeeds.milliEmeralds());
        assertEquals(McItemTradeStatus.BUYABLE_BY_VILLAGER, wheatSeeds.tradeStatus());
        assertTrue(wheatSeeds.buyerProfessions().contains("farmer"));
        assertEquals(2_250, ironHoe.milliEmeralds());
        assertEquals(McItemTradeStatus.BUYABLE_BY_VILLAGER, ironHoe.tradeStatus());
    }

    @Test
    void forbidsTechnicalAndCreativeOnlyItems() {
        McItemValue spawnEgg = McItemValueDefaults.forItem(ResourceLocation.withDefaultNamespace("villager_spawn_egg"));
        McItemValue commandBlock = McItemValueDefaults.forItem(ResourceLocation.withDefaultNamespace("command_block"));

        assertEquals(McItemTradeStatus.FORBIDDEN, spawnEgg.tradeStatus());
        assertEquals(McItemTradeStatus.FORBIDDEN, commandBlock.tradeStatus());
    }

    @Test
    void prefersThePriceTakenFromAVanillaVillagerTrade() {
        ResourceLocation wheat = ResourceLocation.withDefaultNamespace("wheat");
        McItemValue value = McItemValueDefaults.forItem(wheat, Map.of(wheat, 50));

        assertEquals(50, value.milliEmeralds());
    }

    @Test
    void givesDifferentReferenceValuesToDifferentMaterialTiers() {
        McItemValue cobblestone = McItemValueDefaults.forItem(ResourceLocation.withDefaultNamespace("cobblestone"));
        McItemValue ironIngot = McItemValueDefaults.forItem(ResourceLocation.withDefaultNamespace("iron_ingot"));
        McItemValue diamond = McItemValueDefaults.forItem(ResourceLocation.withDefaultNamespace("diamond"));
        McItemValue netheriteIngot = McItemValueDefaults.forItem(ResourceLocation.withDefaultNamespace("netherite_ingot"));

        assertTrue(cobblestone.milliEmeralds() < ironIngot.milliEmeralds());
        assertTrue(ironIngot.milliEmeralds() < diamond.milliEmeralds());
        assertTrue(diamond.milliEmeralds() < netheriteIngot.milliEmeralds());
    }
}
