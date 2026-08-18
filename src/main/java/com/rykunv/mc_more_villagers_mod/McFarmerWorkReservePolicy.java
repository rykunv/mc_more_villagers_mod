package com.rykunv.mc_more_villagers_mod;

import net.minecraft.resources.ResourceLocation;

import java.util.List;

/** Farmer-specific reserve policy, kept independent from a loaded Minecraft world for deterministic tests. */
public final class McFarmerWorkReservePolicy {
    private static final List<ResourceLocation> CROP_PRIORITY = List.of(
            ResourceLocation.withDefaultNamespace("wheat_seeds"),
            ResourceLocation.withDefaultNamespace("carrot"),
            ResourceLocation.withDefaultNamespace("potato"),
            ResourceLocation.withDefaultNamespace("beetroot_seeds"));

    public McVillagerWorkReserve reserve(List<McVillagerWorkReserve.Stack> stacks, int fieldCapacity) {
        int[] reserved = new int[stacks.size()];
        reserveBestHoe(stacks, reserved);
        reserveSeeds(stacks, reserved, Math.max(0, fieldCapacity));
        return new McVillagerWorkReserve(stacks, reserved);
    }

    private void reserveBestHoe(List<McVillagerWorkReserve.Stack> stacks, int[] reserved) {
        int bestSlot = -1;
        int bestDurability = -1;
        for (int slot = 0; slot < stacks.size(); slot++) {
            McVillagerWorkReserve.Stack stack = stacks.get(slot);
            if (stack.usableHoe() && stack.remainingDurability() > bestDurability) {
                bestSlot = slot;
                bestDurability = stack.remainingDurability();
            }
        }
        if (bestSlot >= 0) {
            reserved[bestSlot] = 1;
        }
    }

    private void reserveSeeds(List<McVillagerWorkReserve.Stack> stacks, int[] reserved, int fieldCapacity) {
        ResourceLocation preferredSeed = preferredSeed(stacks);
        if (preferredSeed == null) {
            return;
        }
        int remaining = fieldCapacity;
        for (int slot = 0; slot < stacks.size() && remaining > 0; slot++) {
            McVillagerWorkReserve.Stack stack = stacks.get(slot);
            if (!stack.itemId().equals(preferredSeed)) {
                continue;
            }
            int protectedCount = Math.min(stack.count(), remaining);
            reserved[slot] = protectedCount;
            remaining -= protectedCount;
        }
    }

    private ResourceLocation preferredSeed(List<McVillagerWorkReserve.Stack> stacks) {
        ResourceLocation preferred = null;
        int largestCount = 0;
        for (ResourceLocation candidate : CROP_PRIORITY) {
            int count = stacks.stream().filter(stack -> stack.itemId().equals(candidate)).mapToInt(McVillagerWorkReserve.Stack::count).sum();
            if (count > largestCount) {
                preferred = candidate;
                largestCount = count;
            }
        }
        return preferred;
    }
}
