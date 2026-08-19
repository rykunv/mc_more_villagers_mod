package com.rykunv.mc_more_villagers_mod;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.npc.Villager;

/** Sends server-side field-worker trace events only to clients tracking that villager. */
public final class McFarmerDiagnostics {
    private McFarmerDiagnostics() {}

    public static void trace(Villager villager, String message) {
        if (!villager.level().isClientSide()) {
            MoreVillagersNetwork.sendFarmerDiagnostics(villager, "Фермер " + villager.getUUID() + ": " + message);
        }
    }

    public static String pos(BlockPos position) {
        return position.getX() + ", " + position.getY() + ", " + position.getZ();
    }
}
