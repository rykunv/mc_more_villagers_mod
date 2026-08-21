package com.rykunv.mc_more_villagers_mod;

/** Pure placement rule: a fisherman needs a source-water block and headroom, not a deep pond. */
public final class McFisherFishingSpotRules {
    private McFisherFishingSpotRules() {}

    public static boolean isAssignable(boolean sourceWater, boolean firstBlockAboveIsAir, boolean secondBlockAboveIsAir) {
        return sourceWater && firstBlockAboveIsAir && secondBlockAboveIsAir;
    }
}
