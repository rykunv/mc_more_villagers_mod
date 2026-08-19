package com.rykunv.mc_more_villagers_mod;

/** Keeps one field work session continuous between real actions. */
public final class McFarmerWorkContinuationPolicy {
    private McFarmerWorkContinuationPolicy() {}

    public static boolean shouldSelectNextImmediately(McFarmerFieldAction completedAction) {
        return completedAction != McFarmerFieldAction.NONE;
    }
}
