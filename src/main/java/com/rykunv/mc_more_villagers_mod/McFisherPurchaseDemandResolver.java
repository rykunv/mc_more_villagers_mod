package com.rykunv.mc_more_villagers_mod;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.Map;

/** Offers one fishing-rod purchase only while an assigned fisherman has no usable rod. */
public final class McFisherPurchaseDemandResolver {
    private McFisherPurchaseDemandResolver() {}

    public static List<McVillagerPurchaseOrder> orders(Villager villager, McVillagerWorkInventory inventory,
                                                        Map<ResourceLocation, McTradePrice> prices) {
        if (villager.getVillagerData().getProfession() != net.minecraft.world.entity.npc.VillagerProfession.FISHERMAN
                || inventory.fisherFishingSpot().isEmpty()) return List.of();
        int level = villager.getVillagerData().getLevel();
        for (int slot = 0; slot < inventory.accessibleSlots(level); slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack.is(Items.FISHING_ROD) && stack.getDamageValue() < stack.getMaxDamage() - 1) return List.of();
        }
        ResourceLocation rodId = BuiltInRegistries.ITEM.getKey(Items.FISHING_ROD);
        return prices.containsKey(rodId) ? List.of(new McVillagerPurchaseOrder(rodId, 1, true)) : List.of();
    }
}
