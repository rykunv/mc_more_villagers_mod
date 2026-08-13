package com.rykunv.mc_more_villagers_mod;

import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class McTradePriceDefaultsTest {
    @Test
    void readsTheFinalizedEmeraldLotsFromTheBundledCatalog() {
        Map<ResourceLocation, McTradePrice> prices = McTradePriceDefaults.load();

        assertEquals(new McTradePrice(1, 33), prices.get(ResourceLocation.withDefaultNamespace("diamond_hoe")));
        assertEquals(new McTradePrice(1, 3), prices.get(ResourceLocation.withDefaultNamespace("snowball")));
        assertEquals(new McTradePrice(2, 1), prices.get(ResourceLocation.withDefaultNamespace("oak_log")));
    }
}
