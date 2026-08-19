package com.rykunv.mc_more_villagers_mod;

import net.minecraft.resources.ResourceLocation;

/** Validates that a delayed harvest still targets the crop selected by the farmer. */
public final class McFarmerHarvestValidation {
    private McFarmerHarvestValidation() {}

    public static boolean isExpectedMatureCrop(ResourceLocation expectedCropId, ResourceLocation actualCropId, boolean mature) {
        return mature && expectedCropId.equals(actualCropId);
    }
}
