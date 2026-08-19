package com.rykunv.mc_more_villagers_mod;

import com.google.common.collect.ImmutableMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.npc.Villager;

/** The farmer field worker is a native WORK-activity behavior, not an external tick hook. */
public final class McFarmerFieldBehavior extends Behavior<Villager> {
    public McFarmerFieldBehavior() {
        super(ImmutableMap.of(), Integer.MAX_VALUE);
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, Villager villager) {
        return villager.getCapability(McVillagerWorkInventoryCapability.CAPABILITY)
                .map(inventory -> McFarmerFieldWork.canRunBehavior(villager, level, inventory))
                .orElse(false);
    }

    @Override
    protected void start(ServerLevel level, Villager villager, long gameTime) {
        McFarmerDiagnostics.trace(villager, "начало модовой задачи поля, время=" + gameTime);
    }

    @Override
    protected boolean canStillUse(ServerLevel level, Villager villager, long gameTime) {
        return checkExtraStartConditions(level, villager);
    }

    @Override
    protected void tick(ServerLevel level, Villager villager, long gameTime) {
        villager.getCapability(McVillagerWorkInventoryCapability.CAPABILITY)
                .ifPresent(inventory -> {
                    McFarmerBrainIntegration.syncVanillaWork(villager, inventory.farmerWorkState().isPresent());
                    McFarmerFieldWork.tick(villager, inventory);
                    McFarmerBrainIntegration.syncVanillaWork(villager, inventory.farmerWorkState().isPresent());
                });
    }

    @Override
    protected void stop(ServerLevel level, Villager villager, long gameTime) {
        villager.getCapability(McVillagerWorkInventoryCapability.CAPABILITY)
                .ifPresent(inventory -> {
                    McFarmerDiagnostics.trace(villager, "остановка модовой задачи поля, время=" + gameTime);
                    McFarmerFieldWork.stopBehavior(villager, inventory);
                    McFarmerBrainIntegration.syncVanillaWork(villager, false);
                });
    }
}
