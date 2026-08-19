package com.rykunv.mc_more_villagers_mod;

import com.google.common.collect.ImmutableList;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.schedule.Activity;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/** Adds the mod farmer task to each actual villager Brain only once. */
public final class McFarmerBrainIntegration {
    /** Vanilla WORK target writers occupy priorities through 5 in 1.20.1. */
    private static final int LAST_VANILLA_WORK_TARGET_PRIORITY = 5;
    private static final Map<Villager, Brain<Villager>> INSTALLED_BRAINS =
            Collections.synchronizedMap(new WeakHashMap<>());

    private McFarmerBrainIntegration() {}

    static boolean needsInstallation(boolean currentBrainMatchesStored) {
        return !currentBrainMatchesStored;
    }

    /** Brain ticks lower priorities first, therefore the field target is written last. */
    static int farmerWorkPriority(int lastVanillaWorkTargetPriority) {
        return lastVanillaWorkTargetPriority + 1;
    }

    public static void ensureInstalled(Villager villager) {
        Brain<Villager> brain = villager.getBrain();
        if (!needsInstallation(INSTALLED_BRAINS.get(villager) == brain)) return;
        brain.addActivity(Activity.WORK, farmerWorkPriority(LAST_VANILLA_WORK_TARGET_PRIORITY),
                ImmutableList.of(new McFarmerFieldBehavior()));
        INSTALLED_BRAINS.put(villager, brain);
    }
}
