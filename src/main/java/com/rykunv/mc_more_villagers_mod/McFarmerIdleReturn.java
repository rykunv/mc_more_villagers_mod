package com.rykunv.mc_more_villagers_mod;

/** Pure guard for the optional idle route back to a farmer's composter. */
public final class McFarmerIdleReturn {
    private McFarmerIdleReturn() {}

    public static boolean shouldReturnToComposter(boolean hasFieldWork, boolean hasCurrentWorldComposter,
                                                  boolean isAlreadyNearComposter) {
        return !hasFieldWork && hasCurrentWorldComposter && !isAlreadyNearComposter;
    }
}
