package com.rykunv.mc_more_villagers_mod;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import java.util.LinkedHashMap;
import java.util.Map;

/** Bridges config storage and the price editor. */
public final class McTradePriceEditor {

    private McTradePriceEditor() {
    }

    public static Map<ResourceLocation, McTradePrice> prices() {
        Map<ResourceLocation, McTradePrice> result = new LinkedHashMap<>();
        McTradePriceSettings overrides = McTradePriceSettings.fromConfigLines(MoreVillagersConfig.TRADE_PRICES.get());
        McTradePriceDefaults.load().forEach((id, price) -> {
            if (BuiltInRegistries.ITEM.containsKey(id)) {
                result.put(id, overrides.find(id).orElse(price));
            }
        });
        return result;
    }

    public static void save(Map<ResourceLocation, McTradePrice> prices) {
        McTradePriceSettings settings = McTradePriceSettings.validated(prices,
                id -> BuiltInRegistries.ITEM.get(id).getMaxStackSize());
        MoreVillagersConfig.TRADE_PRICES.set(settings.toConfigLines());
        MoreVillagersConfig.SPEC.save();
    }

}
