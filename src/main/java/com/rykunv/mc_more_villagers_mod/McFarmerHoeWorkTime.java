package com.rykunv.mc_more_villagers_mod;

import net.minecraft.resources.ResourceLocation;

import java.util.Map;

/** Visible preparation duration before a farmer tills one block. */
public final class McFarmerHoeWorkTime {
    public static final int PLANT_TICKS = 12;
    public static final int HARVEST_TICKS = 16;
    private static final Map<ResourceLocation, Integer> TIERS = Map.of(
            ResourceLocation.withDefaultNamespace("stone_hoe"), 1,
            ResourceLocation.withDefaultNamespace("iron_hoe"), 2,
            ResourceLocation.withDefaultNamespace("golden_hoe"), 3,
            ResourceLocation.withDefaultNamespace("diamond_hoe"), 3,
            ResourceLocation.withDefaultNamespace("netherite_hoe"), 4);

    private McFarmerHoeWorkTime() {}

    public static int delayTicks(ResourceLocation hoeId) {
        return Math.max(20, 44 - 6 * TIERS.getOrDefault(hoeId, 0));
    }
}
