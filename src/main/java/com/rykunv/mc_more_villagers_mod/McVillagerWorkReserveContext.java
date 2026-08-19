package com.rykunv.mc_more_villagers_mod;

import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** Read-only data given to one profession's reserve policy. */
public record McVillagerWorkReserveContext(Villager villager, McVillagerWorkInventory inventory,
                                           List<McVillagerWorkReserve.Stack> stacks) {
    public ItemStack stackInSlot(int slot) {
        return inventory.getStackInSlot(slot);
    }
}
