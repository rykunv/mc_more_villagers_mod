package com.rykunv.mc_more_villagers_mod;

import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.ToIntFunction;

/** Serializable client settings shared by the price editor and future villager offers. */
public final class McTradePriceSettings {
    private final Map<ResourceLocation, McTradePrice> prices;

    private McTradePriceSettings(Map<ResourceLocation, McTradePrice> prices) {
        this.prices = Map.copyOf(prices);
    }

    public static McTradePriceSettings validated(Map<ResourceLocation, McTradePrice> prices,
                                                  ToIntFunction<ResourceLocation> maxStackSize) {
        Map<ResourceLocation, McTradePrice> validated = new LinkedHashMap<>();
        prices.forEach((itemId, price) -> {
            if (itemId == null || price == null) {
                throw new IllegalArgumentException("Предмет и цена обязательны");
            }
            int stackSize = maxStackSize.applyAsInt(itemId);
            if (stackSize < 1 || price.bundleSize() > stackSize) {
                throw new IllegalArgumentException("Размер партии превышает размер стака: " + itemId);
            }
            validated.put(itemId, price);
        });
        return new McTradePriceSettings(validated);
    }

    public static McTradePriceSettings fromConfigLines(List<? extends String> lines) {
        Map<ResourceLocation, McTradePrice> parsed = new LinkedHashMap<>();
        for (String line : lines) {
            String[] parts = line.split("\\|", -1);
            if (parts.length != 3) continue;
            try {
                ResourceLocation itemId = new ResourceLocation(parts[0]);
                parsed.put(itemId, new McTradePrice(Integer.parseInt(parts[1]), Integer.parseInt(parts[2])));
            } catch (IllegalArgumentException ignored) {
                // A manually edited invalid line is ignored instead of preventing Minecraft from starting.
            }
        }
        return new McTradePriceSettings(parsed);
    }

    public Optional<McTradePrice> find(ResourceLocation itemId) {
        return Optional.ofNullable(prices.get(itemId));
    }

    public List<String> toConfigLines() {
        List<String> result = new ArrayList<>();
        prices.entrySet().stream()
                .sorted(Map.Entry.comparingByKey(Comparator.comparing(ResourceLocation::toString)))
                .forEach(entry -> result.add(entry.getKey() + "|" + entry.getValue().bundleSize() + "|" + entry.getValue().emeraldPrice()));
        return List.copyOf(result);
    }
}
