package com.rykunv.mc_more_villagers_mod;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/** Converts the live inventory into the deterministic profession reserve policy. */
public final class McVillagerWorkReserveCalculator {
    private McVillagerWorkReserveCalculator() {}

    public static McVillagerWorkReserve forVillager(Villager villager, McVillagerWorkInventory inventory) {
        int accessibleSlots = inventory.accessibleSlots(villager.getVillagerData().getLevel());
        List<McVillagerWorkReserve.Stack> stacks = new ArrayList<>(accessibleSlots);
        for (int slot = 0; slot < accessibleSlots; slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            boolean usableHoe = stack.getItem() instanceof HoeItem && stack.getDamageValue() < stack.getMaxDamage();
            int durability = usableHoe ? stack.getMaxDamage() - stack.getDamageValue() : 0;
            stacks.add(new McVillagerWorkReserve.Stack(BuiltInRegistries.ITEM.getKey(stack.getItem()), stack.getCount(), durability, usableHoe));
        }
        if (villager.getVillagerData().getProfession() == VillagerProfession.FARMER) {
            return inventory.farmerField().map(field -> new McFarmerWorkReservePolicy().reserve(stacks, field.width() * field.length()))
                    .orElseGet(() -> new McVillagerWorkReserve(stacks, new int[stacks.size()]));
        }
        return new McVillagerWorkReserve(stacks, new int[stacks.size()]);
    }
}
