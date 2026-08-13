package com.rykunv.mc_more_villagers_mod;

import net.minecraft.resources.ResourceLocation;

import java.util.Locale;

/** Pure matching logic for the client price editor search box. */
public final class McTradePriceSearch {
    private McTradePriceSearch() {
    }

    public static boolean matches(ResourceLocation itemId, String localizedName, String query) {
        String needle = normalize(query);
        return needle.isEmpty()
                || normalize(itemId.toString()).contains(needle)
                || normalize(localizedName).contains(needle);
    }

    private static String normalize(String value) {
        return value.trim().toLowerCase(Locale.ROOT).replace('ё', 'е');
    }
}
