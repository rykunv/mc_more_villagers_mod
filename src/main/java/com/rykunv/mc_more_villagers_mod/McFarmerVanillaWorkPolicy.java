package com.rykunv.mc_more_villagers_mod;

/** Separates the mod-owned field work from vanilla's unrestricted crop routine. */
public final class McFarmerVanillaWorkPolicy {
    private McFarmerVanillaWorkPolicy() {}

    public static boolean suppressVanillaCropWork(boolean hasAssignedField) {
        return hasAssignedField;
    }
}
