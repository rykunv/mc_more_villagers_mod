package com.rykunv.mc_more_villagers_mod;

import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;

class McVillagerSalePlannerTest {
    private static final ResourceLocation WHEAT = ResourceLocation.fromNamespaceAndPath("minecraft", "wheat");
    private static final ResourceLocation CARROT = ResourceLocation.fromNamespaceAndPath("minecraft", "carrot");
    private static final ResourceLocation POTATO = ResourceLocation.fromNamespaceAndPath("minecraft", "potato");

    @Test
    void keepsOnlyFullPricedBundlesAfterProfessionReserve() {
        Map<ResourceLocation, Integer> stock = new LinkedHashMap<>();
        stock.put(WHEAT, 18);
        stock.put(CARROT, 7);
        stock.put(POTATO, 32);
        Map<ResourceLocation, McTradePrice> prices = Map.of(
                WHEAT, new McTradePrice(8, 3),
                CARROT, new McTradePrice(8, 2),
                POTATO, new McTradePrice(16, 4));

        List<ResourceLocation> selected = McVillagerSalePlanner.select(
                stock, prices, Map.of(WHEAT, 11), List.of(), 8, new Random(5));

        assertEquals(List.of(POTATO), selected);
    }

    @Test
    void retainsStillAvailableOffersBeforeChoosingNewOnes() {
        Map<ResourceLocation, Integer> stock = new LinkedHashMap<>();
        stock.put(WHEAT, 20);
        stock.put(CARROT, 20);
        stock.put(POTATO, 20);
        Map<ResourceLocation, McTradePrice> prices = Map.of(
                WHEAT, new McTradePrice(1, 1), CARROT, new McTradePrice(1, 1), POTATO, new McTradePrice(1, 1));

        List<ResourceLocation> selected = McVillagerSalePlanner.select(
                stock, prices, Map.of(), List.of(CARROT), 2, new Random(2));

        assertEquals(CARROT, selected.get(0));
        assertEquals(2, selected.size());
    }
}
