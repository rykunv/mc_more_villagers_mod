package com.rykunv.mc_more_villagers_mod;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.ItemStack;

/** Chooses and displays one cosmetic active item from a villager's career inventory. */
public final class McVillagerActiveItem {
    private McVillagerActiveItem() {
    }

    public static void refresh(Villager villager, McVillagerWorkInventory inventory) {
        ItemStack active = villager.getVillagerData().getProfession() == net.minecraft.world.entity.npc.VillagerProfession.SHEPHERD
                ? McShepherdPastureWork.activeItem(villager, inventory) : villager.getVillagerData().getProfession() == net.minecraft.world.entity.npc.VillagerProfession.FISHERMAN
                ? McFisherFishingWork.activeItem(villager, inventory) : McFarmerFieldWork.activeItem(villager, inventory);
        villager.setItemSlot(EquipmentSlot.MAINHAND, active);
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
