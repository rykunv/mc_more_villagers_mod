package com.rykunv.mc_more_villagers_mod;

import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** Chooses the stable, sellable part of one villager's career inventory. */
public final class McVillagerSalePlanner {
    private McVillagerSalePlanner() {
    }

    public static List<ResourceLocation> select(Map<ResourceLocation, Integer> stock,
                                                Map<ResourceLocation, McTradePrice> prices,
                                                Map<ResourceLocation, Integer> reserves,
                                                List<ResourceLocation> previous,
                                                int limit,
                                                Random random) {
        if (limit < 1) {
            return List.of();
        }
        List<ResourceLocation> eligible = stock.entrySet().stream()
                .filter(entry -> {
                    McTradePrice price = prices.get(entry.getKey());
                    int reserved = reserves.getOrDefault(entry.getKey(), 0);
                    return price != null && entry.getValue() - reserved >= price.bundleSize();
                })
                .map(Map.Entry::getKey)
                .sorted()
                .toList();
        LinkedHashSet<ResourceLocation> selected = new LinkedHashSet<>();
        for (ResourceLocation itemId : previous) {
            if (eligible.contains(itemId) && selected.size() < limit) {
                selected.add(itemId);
            }
        }
        List<ResourceLocation> remaining = new ArrayList<>(eligible);
        remaining.removeAll(selected);
        Collections.shuffle(remaining, random);
        for (ResourceLocation itemId : remaining) {
            if (selected.size() == limit) {
                break;
            }
            selected.add(itemId);
        }
        return List.copyOf(selected);
    }
}
