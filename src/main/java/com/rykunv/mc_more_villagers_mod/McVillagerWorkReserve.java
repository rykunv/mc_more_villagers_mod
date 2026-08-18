package com.rykunv.mc_more_villagers_mod;

import net.minecraft.resources.ResourceLocation;

import java.util.Arrays;
import java.util.List;

/** Exact, per-slot part of a career inventory that is protected for work. */
public final class McVillagerWorkReserve {
    private final List<Stack> stacks;
    private final int[] reservedBySlot;

    McVillagerWorkReserve(List<Stack> stacks, int[] reservedBySlot) {
        this.stacks = List.copyOf(stacks);
        this.reservedBySlot = Arrays.copyOf(reservedBySlot, reservedBySlot.length);
    }

    public int reservedInSlot(int slot) {
        return slot >= 0 && slot < reservedBySlot.length ? reservedBySlot[slot] : 0;
    }

    public int sellableInSlot(int slot) {
        return slot >= 0 && slot < stacks.size() ? Math.max(0, stacks.get(slot).count() - reservedInSlot(slot)) : 0;
    }

    public int slotCount() {
        return stacks.size();
    }

    public record Stack(ResourceLocation itemId, int count, int remainingDurability, boolean usableHoe) {}
}
