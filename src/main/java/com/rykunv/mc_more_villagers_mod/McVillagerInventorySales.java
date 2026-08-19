package com.rykunv.mc_more_villagers_mod;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffers;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** Server-side integration of career inventory stock into the vanilla trade screen. */
public final class McVillagerInventorySales {
    public static final int MAX_OFFERS = 8;

    private McVillagerInventorySales() {
    }

    public static void prepareForTrading(Villager villager) {
        MerchantOffers offers = villager.getOffers();
        if (!McVillagerTradePolicy.keepVanillaOffers()) {
            offers.clear();
        } else {
            offers.removeIf(McVillagerInventorySaleOffer::isMarked);
        }
        villager.getCapability(McVillagerWorkInventoryCapability.CAPABILITY).ifPresent(inventory -> {
            long gameTime = villager.level().getGameTime();
            McVillagerSaleState state = inventory.saleState();
            Map<ResourceLocation, McTradePrice> prices = McTradePriceEditor.prices();
            List<McVillagerPurchaseOrder> orders = McFarmerPurchaseDemandResolver.orders(villager, inventory, prices);
            for (McVillagerPurchaseOrder order : orders) {
                if (offers.size() >= MAX_OFFERS) break;
                McTradePrice configuredPrice = prices.get(order.itemId());
                if (configuredPrice == null) continue;
                McTradePrice price = McFarmerPurchasePrice.forOrder(order, configuredPrice);
                offers.add(new McVillagerCareerPurchaseOffer(villager, inventory, order, price,
                        () -> McFarmerPurchaseDemandResolver.orders(villager, inventory, McTradePriceEditor.prices()).stream()
                                .anyMatch(current -> current.itemId().equals(order.itemId()) && current.hoe() == order.hoe())));
            }
            state.observeInventoryRevision(inventory.revision(), gameTime);
            McVillagerWorkReserve reserve = McVillagerWorkReserveCalculator.forVillager(villager, inventory);
            Map<ResourceLocation, Integer> stock = sellableStock(villager, inventory, reserve);
            if (state.shouldRefresh(gameTime, Math.floorDiv(villager.level().getDayTime(), 24_000L))) {
                state.setDisplayedItems(McVillagerSalePlanner.select(stock, prices, Map.of(),
                        state.displayedItems(), MAX_OFFERS - offers.size(),
                        new Random(villager.getUUID().getLeastSignificantBits() ^ gameTime)));
                state.markRefreshed(gameTime);
            }
            for (ResourceLocation itemId : state.displayedItems()) {
                McTradePrice price = prices.get(itemId);
                ItemStack template = saleTemplate(villager, inventory, reserve, itemId, price);
                int matchingStock = matchingStock(villager, inventory, reserve, template);
                if (McVillagerSaleEligibility.canSell(price != null, template.hasTag(), matchingStock, price)) {
                    offers.add(new McVillagerInventorySaleOffer(inventory, template, price,
                            matchingStock / price.bundleSize(), inventory.accessibleSlots(villager.getVillagerData().getLevel()), reserve,
                            gameTime, state.willAwardVillagerExperienceForNextSale()));
                }
            }
        });
    }

    public static boolean hasCareerItems(Villager villager) {
        return villager.getCapability(McVillagerWorkInventoryCapability.CAPABILITY)
                .map(inventory -> {
                    for (int slot = 0; slot < inventory.accessibleSlots(villager.getVillagerData().getLevel()); slot++) {
                        if (!inventory.getStackInSlot(slot).isEmpty()) {
                            return true;
                        }
                    }
                    return false;
                }).orElse(false);
    }

    private static Map<ResourceLocation, Integer> sellableStock(Villager villager, McVillagerWorkInventory inventory,
                                                                 McVillagerWorkReserve reserve) {
        Map<ResourceLocation, Integer> result = new LinkedHashMap<>();
        for (int slot = 0; slot < inventory.accessibleSlots(villager.getVillagerData().getLevel()); slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            int sellable = reserve.sellableInSlot(slot);
            if (!stack.isEmpty() && sellable > 0) {
                result.merge(BuiltInRegistries.ITEM.getKey(stack.getItem()), sellable, Integer::sum);
            }
        }
        return result;
    }

    private static ItemStack saleTemplate(Villager villager, McVillagerWorkInventory inventory, McVillagerWorkReserve reserve,
                                          ResourceLocation itemId, McTradePrice price) {
        if (price == null) return ItemStack.EMPTY;
        for (int slot = 0; slot < inventory.accessibleSlots(villager.getVillagerData().getLevel()); slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (!stack.isEmpty() && reserve.sellableInSlot(slot) >= price.bundleSize()
                    && BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(itemId)) {
                return stack.copy();
            }
        }
        return ItemStack.EMPTY;
    }

    private static int matchingStock(Villager villager, McVillagerWorkInventory inventory, McVillagerWorkReserve reserve,
                                     ItemStack template) {
        if (template.isEmpty()) {
            return 0;
        }
        int total = 0;
        for (int slot = 0; slot < inventory.accessibleSlots(villager.getVillagerData().getLevel()); slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (ItemStack.isSameItemSameTags(stack, template)) {
                total += reserve.sellableInSlot(slot);
            }
        }
        return total;
    }

}
