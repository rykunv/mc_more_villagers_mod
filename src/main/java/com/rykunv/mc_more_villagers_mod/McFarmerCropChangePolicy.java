package com.rykunv.mc_more_villagers_mod;

/** Keeps accidental field-wide crop changes behind an explicit confirmation. */
public final class McFarmerCropChangePolicy {
    private McFarmerCropChangePolicy() { }

    public static boolean requiresConfirmation(McFarmerCropChoice.Kind current, McFarmerCropChoice.Kind requested) {
        return current != null && current != requested;
    }
}
