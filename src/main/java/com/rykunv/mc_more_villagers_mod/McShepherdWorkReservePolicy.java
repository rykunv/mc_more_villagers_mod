package com.rykunv.mc_more_villagers_mod;

import net.minecraft.resources.ResourceLocation;
import java.util.List;

/** Keeps one usable pair of shears and breeding wheat out of the sale stock. */
public final class McShepherdWorkReservePolicy implements McVillagerWorkReservePolicy {
    private static final ResourceLocation SHEARS = ResourceLocation.withDefaultNamespace("shears");
    private static final ResourceLocation WHEAT = ResourceLocation.withDefaultNamespace("wheat");
    @Override public McVillagerWorkReserve reserve(McVillagerWorkReserveContext context) {
        List<McVillagerWorkReserve.Stack> stacks = context.stacks(); int[] reserved = new int[stacks.size()];
        boolean shearsReserved = false; int wheat = 0;
        for (int i = 0; i < stacks.size(); i++) {
            McVillagerWorkReserve.Stack stack = stacks.get(i);
            if (!shearsReserved && stack.itemId().equals(SHEARS) && stack.remainingDurability() > 0) { reserved[i] = 1; shearsReserved = true; }
            if (stack.itemId().equals(WHEAT) && wheat < 16) { int keep = Math.min(stack.count(), 16 - wheat); reserved[i] = Math.max(reserved[i], keep); wheat += keep; }
        }
        return new McVillagerWorkReserve(stacks, reserved);
    }
}
