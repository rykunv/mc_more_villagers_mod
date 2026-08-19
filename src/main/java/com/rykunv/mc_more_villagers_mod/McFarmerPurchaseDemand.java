package com.rykunv.mc_more_villagers_mod;

import net.minecraft.resources.ResourceLocation;

/** Immutable summary of the inputs a farmer currently needs from the player. */
public record McFarmerPurchaseDemand(boolean needsHoe, ResourceLocation seedId, int seedDeficit) {
    public static final int MINIMUM_SEED_RESERVE = 16;
    public static final int MAXIMUM_SEED_RESERVE = 64;

    public static McFarmerPurchaseDemand forField(McFarmerField field, ResourceLocation seedId, int storedSeeds,
                                                   boolean hasUsableHoe, boolean hasTillableCell) {
        int fieldReserve = Math.max(MINIMUM_SEED_RESERVE, (field.width() * field.length() + 3) / 4);
        int seedTarget = Math.min(MAXIMUM_SEED_RESERVE, fieldReserve);
        return new McFarmerPurchaseDemand(hasTillableCell && !hasUsableHoe, seedId,
                Math.max(0, seedTarget - Math.max(0, storedSeeds)));
    }
}
