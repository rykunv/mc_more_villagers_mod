package com.rykunv.mc_more_villagers_mod;

/** Vanilla WORK route writers must yield while a mod career action owns the villager's route. */
public final class McVillagerWorkSuppressionPolicy {
    private McVillagerWorkSuppressionPolicy() {}

    public static boolean shouldSuppress(boolean farmerAction, boolean shepherdAction, boolean fisherAction) {
        return farmerAction || shepherdAction || fisherAction;
    }
}
