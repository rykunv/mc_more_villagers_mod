package com.rykunv.mc_more_villagers_mod;

import net.minecraft.core.BlockPos;

import java.util.Optional;

/** Pure decision for keeping an assigned-field route authoritative while work is pending. */
public final class McFarmerWalkTargetPolicy {
    private McFarmerWalkTargetPolicy() {}

    public static boolean shouldWrite(BlockPos expected, Optional<BlockPos> current) {
        return current.isEmpty() || !current.orElseThrow().equals(expected);
    }
}
