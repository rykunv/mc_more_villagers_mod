package com.rykunv.mc_more_villagers_mod;

import net.minecraft.resources.ResourceLocation;

/** Keeps one fishing rod with usable durability in the fisherman's work stock. */
public final class McFisherWorkReservePolicy implements McVillagerWorkReservePolicy {
    private static final ResourceLocation FISHING_ROD = ResourceLocation.withDefaultNamespace("fishing_rod");

    @Override
    public McVillagerWorkReserve reserve(McVillagerWorkReserveContext context) {
        int[] reserved = new int[context.stacks().size()];
        for (int slot = 0; slot < context.stacks().size(); slot++) {
            McVillagerWorkReserve.Stack stack = context.stacks().get(slot);
            if (stack.itemId().equals(FISHING_ROD) && stack.remainingDurability() > 1) {
                reserved[slot] = 1;
                break;
            }
        }
        return new McVillagerWorkReserve(context.stacks(), reserved);
    }
}
