package com.rykunv.mc_more_villagers_mod;

import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class McTradePriceSearchTest {
    @Test
    void matchesBothLocalizedNameAndItemIdIgnoringCase() {
        ResourceLocation diamondHoe = ResourceLocation.withDefaultNamespace("diamond_hoe");

        assertTrue(McTradePriceSearch.matches(diamondHoe, "Алмазная мотыга", "мотыга"));
        assertTrue(McTradePriceSearch.matches(diamondHoe, "Алмазная мотыга", "DIAMOND_HOE"));
        assertFalse(McTradePriceSearch.matches(diamondHoe, "Алмазная мотыга", "ведро"));
    }

    @Test
    void treatsRussianYoAsYeAndIgnoresExtraSpaces() {
        ResourceLocation birchLog = ResourceLocation.withDefaultNamespace("birch_log");

        assertTrue(McTradePriceSearch.matches(birchLog, "Берёзовое бревно", "  березовое  "));
    }
}
