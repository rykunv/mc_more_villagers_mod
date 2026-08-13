package com.rykunv.mc_more_villagers_mod;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.resources.ResourceLocation;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/** Loads the finalized player-facing prices exported from the project price catalog. */
public final class McTradePriceDefaults {
    private static final String RESOURCE_PATH = "/data/mc_more_villagers_mod/economy/mc_trade_prices.json";

    private McTradePriceDefaults() {
    }

    public static Map<ResourceLocation, McTradePrice> load() {
        try (InputStream stream = McTradePriceDefaults.class.getResourceAsStream(RESOURCE_PATH)) {
            if (stream == null) {
                throw new IllegalStateException("Не найден встроенный каталог цен: " + RESOURCE_PATH);
            }
            try (InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                return parse(JsonParser.parseReader(reader).getAsJsonObject());
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Не удалось прочитать встроенный каталог цен", exception);
        }
    }

    static Map<ResourceLocation, McTradePrice> parse(JsonObject root) {
        Map<ResourceLocation, McTradePrice> result = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> entry : root.getAsJsonObject("prices").entrySet()) {
            JsonObject price = entry.getValue().getAsJsonObject();
            result.put(new ResourceLocation(entry.getKey()), new McTradePrice(
                    price.get("bundle_size").getAsInt(),
                    price.get("emerald_price").getAsInt()));
        }
        return Map.copyOf(result);
    }
}
