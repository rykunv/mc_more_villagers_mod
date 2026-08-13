package com.rykunv.mc_more_villagers_mod;

import net.minecraftforge.common.ForgeConfigSpec;

import java.util.List;

public final class MoreVillagersConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue DETAILED_DIAGNOSTICS;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> TRADE_PRICES;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.push("diagnostics");
        DETAILED_DIAGNOSTICS = builder
                .comment("Показывать подробные сообщения mc_more_villagers_mod в чате и записывать их в отдельный файл журнала.")
                .define("detailed_diagnostics", false);
        builder.pop();
        builder.push("economy");
        TRADE_PRICES = builder
                .comment("Переопределения торговых цен: minecraft:item|размер_партии|цена_в_изумрудах.")
                .defineListAllowEmpty("trade_prices", List::of, value -> value instanceof String);
        builder.pop();
        SPEC = builder.build();
    }

    private MoreVillagersConfig() {
    }
}
