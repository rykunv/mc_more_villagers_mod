package com.rykunv.mc_more_villagers_mod;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.npc.Villager;
import java.util.List;
import java.util.Map;

/** Collects profession-specific orders for the common trading screen. */
public final class McVillagerPurchaseDemandResolver {
    private McVillagerPurchaseDemandResolver() {}
    public static List<McVillagerPurchaseOrder> orders(Villager villager, McVillagerWorkInventory inventory, Map<ResourceLocation, McTradePrice> prices) {
        if (villager.getVillagerData().getProfession() == net.minecraft.world.entity.npc.VillagerProfession.FARMER) return McFarmerPurchaseDemandResolver.orders(villager, inventory, prices);
        if (villager.getVillagerData().getProfession() == net.minecraft.world.entity.npc.VillagerProfession.SHEPHERD) return McShepherdPurchaseDemandResolver.orders(villager, inventory, prices);
        if (villager.getVillagerData().getProfession() == net.minecraft.world.entity.npc.VillagerProfession.FISHERMAN) return McFisherPurchaseDemandResolver.orders(villager, inventory, prices);
        return List.of();
    }
}
