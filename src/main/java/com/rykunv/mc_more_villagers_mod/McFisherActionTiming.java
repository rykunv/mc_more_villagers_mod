package com.rykunv.mc_more_villagers_mod;

/** Balanced, level-based timing for an autonomous fishing cycle. */
public final class McFisherActionTiming {
    private static final int ABSOLUTE_MINIMUM_TICKS = 200;

    private McFisherActionTiming() {}

    public static int waitTicks(int villagerLevel, int lureLevel, double randomUnit) {
        int level = Math.max(1, Math.min(5, villagerLevel));
        int proficiency = level - 1;
        int minimum = 400 - proficiency * 25;
        int maximum = 800 - proficiency * 75;
        double roll = Math.max(0.0D, Math.min(1.0D, randomUnit));
        int randomized = (int) Math.round(maximum - roll * (maximum - minimum));
        return Math.max(ABSOLUTE_MINIMUM_TICKS, randomized - lureLevel * 20);
    }

    public static int cooldownTicks() {
        return 40;
    }
}
