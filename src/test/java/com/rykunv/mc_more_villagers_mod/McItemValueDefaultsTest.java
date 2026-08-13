package com.rykunv.mc_more_villagers_mod;

import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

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
}
