package com.rykunv.mc_more_villagers_mod;

import net.minecraft.resources.ResourceLocation;

/** One player-to-villager order shown through the standard trading UI. */
public record McVillagerPurchaseOrder(ResourceLocation itemId, int uses, boolean hoe) {
    public McVillagerPurchaseOrder {
        if (uses < 1) throw new IllegalArgumentException("У заказа должен быть хотя бы один обмен");
    }
}
