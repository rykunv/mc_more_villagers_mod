package com.rykunv.mc_more_villagers_mod;

import net.minecraft.resources.ResourceLocation;

/** Keeps the fisherman work tick strictly isolated from every other profession. */
public final class McFisherWorkTickPolicy {
    private static final ResourceLocation FISHERMAN = ResourceLocation.withDefaultNamespace("fisherman");

    private McFisherWorkTickPolicy() {}

    public static boolean shouldRun(ResourceLocation professionId) {
        return FISHERMAN.equals(professionId);
    }
}
