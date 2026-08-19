package com.rykunv.mc_more_villagers_mod;

import net.minecraft.resources.ResourceLocation;

import java.util.List;

/** Lists mutually exclusive hoe offers that satisfy one missing-tool demand. */
public final class McFarmerPurchasePlanner {
    private static final List<ResourceLocation> HOES = List.of(
            ResourceLocation.withDefaultNamespace("wooden_hoe"),
            ResourceLocation.withDefaultNamespace("stone_hoe"),
            ResourceLocation.withDefaultNamespace("golden_hoe"),
            ResourceLocation.withDefaultNamespace("iron_hoe"),
            ResourceLocation.withDefaultNamespace("diamond_hoe"),
            ResourceLocation.withDefaultNamespace("netherite_hoe"));

    private McFarmerPurchasePlanner() {}

    public static List<ResourceLocation> hoeChoices(int villagerLevel) {
        return HOES.stream().filter(id -> McFarmerToolProgression.isHoeAllowed(villagerLevel, id)).toList();
    }
}
