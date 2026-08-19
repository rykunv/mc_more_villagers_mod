package com.rykunv.mc_more_villagers_mod;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.VillagerGoalPackages;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.schedule.Activity;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/** Adds the mod farmer task to each actual villager Brain only once. */
public final class McFarmerBrainIntegration {
    /** Vanilla WORK target writers occupy priorities through 5 in 1.20.1. */
    private static final int LAST_VANILLA_WORK_TARGET_PRIORITY = 5;
    private static final Field AVAILABLE_BEHAVIORS = resolveAvailableBehaviorsField();
    private static final Map<Villager, Registration> REGISTRATIONS =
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
        Registration registration = REGISTRATIONS.get(villager);
        if (!needsInstallation(registration != null && registration.brain == brain)) return;
        McFarmerFieldBehavior behavior = new McFarmerFieldBehavior();
        brain.addActivityWithConditions(Activity.WORK,
                ImmutableList.of(Pair.of(farmerWorkPriority(LAST_VANILLA_WORK_TARGET_PRIORITY), behavior)),
                workRequirements());
        REGISTRATIONS.put(villager, new Registration(brain, behavior));
    }

    /** Pauses only vanilla WORK tasks while the assigned field has a pending action. */
    public static void syncVanillaWork(Villager villager, boolean hasPendingFieldAction) {
        ensureInstalled(villager);
        Registration registration = REGISTRATIONS.get(villager);
        boolean shouldSuppress = McFarmerVanillaWorkPolicy.suppressVanillaWork(hasPendingFieldAction);
        if (registration.vanillaWorkSuppressed == shouldSuppress) return;
        if (shouldSuppress) {
            stopAndRemoveVanillaWork(villager, registration);
            McFarmerDiagnostics.trace(villager, "vanilla-задачи WORK приостановлены: активна задача поля");
        } else {
            restoreVanillaWork(villager, registration);
            McFarmerDiagnostics.trace(villager, "vanilla-задачи WORK восстановлены: активной задачи поля нет");
        }
        registration.vanillaWorkSuppressed = shouldSuppress;
    }

    private static ImmutableSet<Pair<MemoryModuleType<?>, MemoryStatus>> workRequirements() {
        return ImmutableSet.of(Pair.of(MemoryModuleType.JOB_SITE, MemoryStatus.VALUE_PRESENT));
    }

    /** Works in both the development mappings and the reobfuscated Minecraft runtime. */
    private static Field resolveAvailableBehaviorsField() {
        for (String name : new String[]{"availableBehaviorsByPriority", "f_21845_"}) {
            try {
                Field field = Brain.class.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
                // Try the other mapping name.
            }
        }
        throw new IllegalStateException("Не найдено поле vanilla-задач Brain");
    }

    private static void restoreVanillaWork(Villager villager, Registration registration) {
        registration.brain.addActivityWithConditions(Activity.WORK,
                VillagerGoalPackages.getWorkPackage(villager.getVillagerData().getProfession(), 0.5F), workRequirements());
    }

    private static void stopAndRemoveVanillaWork(Villager villager, Registration registration) {
        for (Map<Activity, Set<BehaviorControl<? super Villager>>> byActivity : availableBehaviors(registration.brain).values()) {
            Set<BehaviorControl<? super Villager>> workBehaviors = byActivity.get(Activity.WORK);
            if (workBehaviors == null) continue;
            for (BehaviorControl<? super Villager> behavior : new ArrayList<>(workBehaviors)) {
                if (behavior == registration.fieldBehavior) continue;
                behavior.doStop((ServerLevel) villager.level(), villager, villager.level().getGameTime());
                workBehaviors.remove(behavior);
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static Map<Integer, Map<Activity, Set<BehaviorControl<? super Villager>>>> availableBehaviors(Brain<Villager> brain) {
        try {
            return (Map<Integer, Map<Activity, Set<BehaviorControl<? super Villager>>>>) AVAILABLE_BEHAVIORS.get(brain);
        } catch (IllegalAccessException exception) {
            throw new IllegalStateException("Не удалось получить vanilla WORK-задачи жителя", exception);
        }
    }

    private static final class Registration {
        private final Brain<Villager> brain;
        private final McFarmerFieldBehavior fieldBehavior;
        private boolean vanillaWorkSuppressed;

        private Registration(Brain<Villager> brain, McFarmerFieldBehavior fieldBehavior) {
            this.brain = brain;
            this.fieldBehavior = fieldBehavior;
        }
    }
}
