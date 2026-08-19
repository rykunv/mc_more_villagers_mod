package com.rykunv.mc_more_villagers_mod;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.Items;
import java.util.List;
import java.util.Map;

/** One bounded order per missing shepherd work resource. */
public final class McShepherdPurchaseDemandResolver {
    private McShepherdPurchaseDemandResolver() {}
    public static List<McVillagerPurchaseOrder> orders(Villager villager, McVillagerWorkInventory inventory, Map<ResourceLocation, McTradePrice> prices) {
        if (villager.getVillagerData().getProfession() != net.minecraft.world.entity.npc.VillagerProfession.SHEPHERD || inventory.shepherdPasture().isEmpty()) return List.of();
        int level = villager.getVillagerData().getLevel();
        if (!has(inventory, level, Items.SHEARS) && prices.containsKey(BuiltInRegistries.ITEM.getKey(Items.SHEARS))) return List.of(new McVillagerPurchaseOrder(BuiltInRegistries.ITEM.getKey(Items.SHEARS), 1, true));
        if (count(inventory, level, Items.WHEAT) < 2 && prices.containsKey(BuiltInRegistries.ITEM.getKey(Items.WHEAT))) return List.of(new McVillagerPurchaseOrder(BuiltInRegistries.ITEM.getKey(Items.WHEAT), 1, false));
        return List.of();
    }
    private static boolean has(McVillagerWorkInventory inventory, int level, net.minecraft.world.item.Item item) { return count(inventory, level, item) > 0; }
    private static int count(McVillagerWorkInventory inventory, int level, net.minecraft.world.item.Item item) { int n=0; for(int i=0;i<inventory.accessibleSlots(level);i++) if(inventory.getStackInSlot(i).is(item)) n+=inventory.getStackInSlot(i).getCount(); return n; }
}
