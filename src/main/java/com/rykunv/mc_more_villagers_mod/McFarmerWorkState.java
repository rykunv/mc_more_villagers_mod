package com.rykunv.mc_more_villagers_mod;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;

import java.util.Optional;

/** Persisted server-side snapshot of the farmer's current target. */
public record McFarmerWorkState(McFarmerFieldAction action, BlockPos target, long completesAtGameTime,
                                ResourceLocation cropId) {
    /** Negative value encodes the game time when a route towards the target began. */
    public boolean isWalking() { return completesAtGameTime < 0L; }
    public long walkStartedAtGameTime() { return -completesAtGameTime - 1L; }
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putString("Action", action.name());
        tag.putLong("Target", target.asLong());
        tag.putLong("CompletesAt", completesAtGameTime);
        tag.putString("Crop", cropId.toString());
        return tag;
    }

    public static Optional<McFarmerWorkState> fromNbt(CompoundTag tag) {
        try {
            McFarmerFieldAction action = McFarmerFieldAction.valueOf(tag.getString("Action"));
            ResourceLocation crop = ResourceLocation.tryParse(tag.getString("Crop"));
            if (action == McFarmerFieldAction.NONE || crop == null) return Optional.empty();
            return Optional.of(new McFarmerWorkState(action, BlockPos.of(tag.getLong("Target")), tag.getLong("CompletesAt"), crop));
        } catch (IllegalArgumentException ignored) {
            return Optional.empty();
        }
    }
}
