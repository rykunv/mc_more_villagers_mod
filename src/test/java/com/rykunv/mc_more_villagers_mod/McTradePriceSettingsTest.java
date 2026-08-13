package com.rykunv.mc_more_villagers_mod;

import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class McTradePriceSettingsTest {
    @Test
    void serializesOnlyIntegerBundleAndEmeraldPrice() {
        ResourceLocation diamondHoe = ResourceLocation.withDefaultNamespace("diamond_hoe");
        McTradePriceSettings settings = McTradePriceSettings.fromConfigLines(List.of(
                "minecraft:diamond_hoe|1|33"
        ));

        assertEquals(new McTradePrice(1, 33), settings.find(diamondHoe).orElseThrow());
        assertEquals(List.of("minecraft:diamond_hoe|1|33"), settings.toConfigLines());
    }

    @Test
    void rejectsNonPositiveValuesAndBundleLargerThanStack() {
        assertThrows(IllegalArgumentException.class, () -> new McTradePrice(0, 1));
        assertThrows(IllegalArgumentException.class, () -> new McTradePrice(1, 0));
        assertThrows(IllegalArgumentException.class, () -> McTradePriceSettings.validated(
                Map.of(ResourceLocation.withDefaultNamespace("diamond_hoe"), new McTradePrice(2, 33)),
                ignored -> 1
        ));
    }

    @Test
    void reportsThePerItemPriceFromTheIntegerLot() {
        assertEquals(0.5, new McTradePrice(2, 1).emeraldsPerItem());
        assertEquals(33.0, new McTradePrice(1, 33).emeraldsPerItem());
    }
}
