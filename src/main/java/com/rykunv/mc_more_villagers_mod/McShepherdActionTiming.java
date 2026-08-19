package com.rykunv.mc_more_villagers_mod;

/** Visible level-based preparation time for each shepherd interaction with an animal. */
public final class McShepherdActionTiming {
    private McShepherdActionTiming() {
    }

    public static int shearTicks(int villagerLevel) {
        return ticksFor(villagerLevel);
    }

    public static int feedTicks(int villagerLevel) {
        return ticksFor(villagerLevel);
    }

    private static int ticksFor(int villagerLevel) {
        int level = Math.max(1, Math.min(5, villagerLevel));
        return 45 - 5 * level;
    }
}
