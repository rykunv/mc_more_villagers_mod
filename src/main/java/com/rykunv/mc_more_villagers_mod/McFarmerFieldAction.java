package com.rykunv.mc_more_villagers_mod;

/** One atomic farmer action, ordered like a player would naturally tend a field. */
public enum McFarmerFieldAction {
    HARVEST, PLANT, TILL, NONE;

    public static McFarmerFieldAction choose(boolean hasMaturePreferredCrop, boolean hasSeed,
                                             boolean hasEmptyFarmland, boolean hasTillableGround, boolean hasHoe) {
        if (hasMaturePreferredCrop && hasSeed) return HARVEST;
        if (hasEmptyFarmland && hasSeed) return PLANT;
        if (hasTillableGround && hasHoe) return TILL;
        return NONE;
    }
}
