package com.rykunv.mc_more_villagers_mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Server-side adapter that turns a farmer's live work state into safe purchase orders. */
public final class McFarmerPurchaseDemandResolver {
    private McFarmerPurchaseDemandResolver() {}

    public static List<McVillagerPurchaseOrder> orders(Villager villager, McVillagerWorkInventory inventory,
                                                        Map<ResourceLocation, McTradePrice> prices) {
        if (villager.getVillagerData().getProfession() != net.minecraft.world.entity.npc.VillagerProfession.FARMER) return List.of();
        McFarmerField field = inventory.farmerField().orElse(null);
        McFarmerCrop crop = inventory.farmerCrop().orElse(null);
        if (field == null || crop == null) return List.of();
        int level = villager.getVillagerData().getLevel();
        ResourceLocation seedId = BuiltInRegistries.ITEM.getKey(crop.seed());
        McFarmerPurchaseDemand demand = McFarmerPurchaseDemand.forField(field, seedId, count(inventory, crop.seed(), level),
                hasUsableHoe(inventory, level), hasTillableCell(villager, field));
        List<McVillagerPurchaseOrder> result = new ArrayList<>();
        if (demand.seedDeficit() > 0) addSeedOrder(result, inventory, level, demand, prices);
        if (demand.needsHoe()) {
            for (ResourceLocation hoeId : McFarmerPurchasePlanner.hoeChoices(level)) {
                McTradePrice price = prices.get(hoeId);
                if (isBuyable(hoeId) && price != null)
                    result.add(new McVillagerPurchaseOrder(hoeId, 1, true));
            }
        }
        return List.copyOf(result);
    }

    private static void addSeedOrder(List<McVillagerPurchaseOrder> result, McVillagerWorkInventory inventory, int level,
                                     McFarmerPurchaseDemand demand, Map<ResourceLocation, McTradePrice> prices) {
        McTradePrice price = prices.get(demand.seedId());
        if (!isBuyable(demand.seedId()) || price == null) return;
        int uses = (demand.seedDeficit() + price.bundleSize() - 1) / price.bundleSize();
        int quantity = uses * price.bundleSize();
        if (canInsert(inventory, level, demand.seedId(), quantity)) result.add(new McVillagerPurchaseOrder(demand.seedId(), uses, false));
    }

    private static boolean isBuyable(ResourceLocation itemId) {
        McItemValue value = McItemValueDefaults.forItem(itemId);
        return value.tradeStatus() == McItemTradeStatus.BUYABLE_BY_VILLAGER && value.buyerProfessions().contains("farmer");
    }
    private static boolean hasUsableHoe(McVillagerWorkInventory inventory, int level) {
        if (McFarmerToolProgression.isUsableHoe(level, inventory.farmerTool())) return true;
        for (int slot = 0; slot < inventory.accessibleSlots(level); slot++) if (McFarmerToolProgression.isUsableHoe(level, inventory.getStackInSlot(slot))) return true;
        return false;
    }
    private static int count(McVillagerWorkInventory inventory, net.minecraft.world.item.Item item, int level) {
        int result = 0; for (int slot = 0; slot < inventory.accessibleSlots(level); slot++) if (inventory.getStackInSlot(slot).is(item)) result += inventory.getStackInSlot(slot).getCount(); return result;
    }
    private static boolean canInsert(McVillagerWorkInventory inventory, int level, ResourceLocation itemId, int quantity) {
        net.minecraft.world.item.Item item = BuiltInRegistries.ITEM.get(itemId); if (item == Items.AIR) return false;
        ItemStack remaining = new ItemStack(item, quantity);
        for (int slot = 0; slot < inventory.accessibleSlots(level) && !remaining.isEmpty(); slot++) remaining = inventory.insertItem(slot, remaining, true);
        return remaining.isEmpty();
    }
    private static boolean hasTillableCell(Villager villager, McFarmerField field) {
        for (int x = field.minX(); x <= field.maxX(); x++) for (int y = field.minY(); y <= field.maxY(); y++) for (int z = field.minZ(); z <= field.maxZ(); z++) {
            BlockPos pos = new BlockPos(x, y, z);
            if (!villager.level().getBlockState(pos.above()).isAir()) continue;
            if (villager.level().getBlockState(pos).is(Blocks.DIRT) || villager.level().getBlockState(pos).is(Blocks.GRASS_BLOCK)
                    || villager.level().getBlockState(pos).is(Blocks.DIRT_PATH) || villager.level().getBlockState(pos).is(Blocks.COARSE_DIRT)) return true;
        }
        return false;
    }
}
