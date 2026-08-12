package com.rykunv.mc_more_villagers_mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.CompassItem;

import java.util.Optional;

public final class VillageCompassTarget {
    public static final int TARGET_REFRESH_TICKS = 20;
    private VillageCompassTarget() {
    }

    public static Optional<BlockPos> fromLocatedVillage(Optional<BlockPos> locatedVillage) {
        return locatedVillage;
    }

    public static boolean shouldRefreshTarget(boolean selected, long gameTime) {
        return selected && gameTime % TARGET_REFRESH_TICKS == 0;
    }

    public static GlobalPos readLodestoneTarget(CompoundTag tag) {
        return tag == null ? null : CompassItem.getLodestonePosition(tag);
    }
}
