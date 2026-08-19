package com.rykunv.mc_more_villagers_mod;

import java.util.List;

/** One atomic farmer action, ordered like a player would naturally tend a field. */
public enum McFarmerFieldAction {
    TILL, PLANT, HARVEST, NONE;

    public static List<McFarmerFieldAction> workOrder() {
        return List.of(TILL, PLANT, HARVEST);
    }

    public static McFarmerFieldAction choose(boolean hasMaturePreferredCrop, boolean hasSeed,
                                             boolean hasEmptyFarmland, boolean hasTillableGround, boolean hasHoe) {
        if (hasTillableGround && hasHoe) return TILL;
        if (hasEmptyFarmland && hasSeed) return PLANT;
        // The last seed may have been spent on the final empty cell. Harvesting must
        // still happen, otherwise the farmer can never replenish its own stock.
        if (hasMaturePreferredCrop) return HARVEST;
        return NONE;
    }
}
