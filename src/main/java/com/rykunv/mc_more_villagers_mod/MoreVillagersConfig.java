package com.rykunv.mc_more_villagers_mod;

import net.minecraftforge.common.ForgeConfigSpec;

public final class MoreVillagersConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue DETAILED_DIAGNOSTICS;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.push("diagnostics");
        DETAILED_DIAGNOSTICS = builder
                .comment("Показывать подробные сообщения mc_more_villagers_mod в чате и записывать их в отдельный файл журнала.")
                .define("detailed_diagnostics", false);
        builder.pop();
        SPEC = builder.build();
    }

    private MoreVillagersConfig() {
    }
}
