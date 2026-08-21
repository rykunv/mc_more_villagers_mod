package com.rykunv.mc_more_villagers_mod;

import net.minecraft.resources.ResourceLocation;

/** The fisherman holds a rod only while the fishing animation should be visible. */
public final class McFisherFishingVisualPolicy {
    private McFisherFishingVisualPolicy() {}

    public static boolean shouldRender(ResourceLocation mainHandItemId) {
        return ResourceLocation.withDefaultNamespace("fishing_rod").equals(mainHandItemId);
    }
}
