package com.rykunv.mc_more_villagers_mod;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.ItemStack;

/** Chooses and displays one cosmetic active item from a villager's career inventory. */
public final class McVillagerActiveItem {
    public static final int CHANGE_INTERVAL_TICKS = 200;

    private McVillagerActiveItem() {
    }

    public static void refresh(Villager villager, McVillagerWorkInventory inventory) {
        int accessibleSlots = inventory.accessibleSlots(villager.getVillagerData().getLevel());
        boolean[] occupied = new boolean[accessibleSlots];
        int nonEmptySlots = 0;
        for (int slot = 0; slot < accessibleSlots; slot++) {
            occupied[slot] = !inventory.getStackInSlot(slot).isEmpty();
            if (occupied[slot]) {
                nonEmptySlots++;
            }
        }
        if (nonEmptySlots == 0) {
            villager.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            return;
        }
        int slot = chooseSlot(occupied, villager.getRandom().nextInt(nonEmptySlots));
        villager.setItemSlot(EquipmentSlot.MAINHAND, inventory.getStackInSlot(slot).copyWithCount(1));
        villager.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
    }

    static int chooseSlot(boolean[] occupied, int selectedNonEmptyIndex) {
        int remaining = selectedNonEmptyIndex;
        for (int slot = 0; slot < occupied.length; slot++) {
            if (occupied[slot] && remaining-- == 0) {
                return slot;
            }
        }
        return -1;
    }
}
