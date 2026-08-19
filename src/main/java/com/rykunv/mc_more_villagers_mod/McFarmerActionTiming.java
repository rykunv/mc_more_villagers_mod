package com.rykunv.mc_more_villagers_mod;

/** Level-based preparation time for farming actions that do not use a hoe. */
public final class McFarmerActionTiming {
    private McFarmerActionTiming() {}

    public static int plantTicks(int villagerLevel) {
        return 20 - 2 * clampLevel(villagerLevel);
    }

    public static int harvestTicks(int villagerLevel) {
        return 31 - 3 * clampLevel(villagerLevel);
    }

    private static int clampLevel(int villagerLevel) {
        return Math.max(1, Math.min(5, villagerLevel));
    }
}
