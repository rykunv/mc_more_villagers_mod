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
            state.observeInventoryRevision(inventory.revision(), gameTime);
            Map<ResourceLocation, Integer> stock = stock(villager, inventory);
            Map<ResourceLocation, McTradePrice> prices = McTradePriceEditor.prices();
            if (state.shouldRefresh(gameTime, Math.floorDiv(villager.level().getDayTime(), 24_000L))) {
                state.setDisplayedItems(McVillagerSalePlanner.select(stock, prices, necessaryItems(villager, stock),
                        state.displayedItems(), MAX_OFFERS,
                        new Random(villager.getUUID().getLeastSignificantBits() ^ gameTime)));
                state.markRefreshed(gameTime);
            }
            Map<ResourceLocation, Integer> reserves = necessaryItems(villager, stock);
            for (ResourceLocation itemId : state.displayedItems()) {
                McTradePrice price = prices.get(itemId);
                int sellable = stock.getOrDefault(itemId, 0) - reserves.getOrDefault(itemId, 0);
                ItemStack template = saleTemplate(villager, inventory, itemId);
                int matchingStock = matchingStock(villager, inventory, template);
                if (McVillagerSaleEligibility.canSell(price != null, template.hasTag(), matchingStock, price)) {
                    offers.add(new McVillagerInventorySaleOffer(inventory, template, price,
                            matchingStock / price.bundleSize(), inventory.accessibleSlots(villager.getVillagerData().getLevel()),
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

    private static Map<ResourceLocation, Integer> stock(Villager villager, McVillagerWorkInventory inventory) {
        Map<ResourceLocation, Integer> result = new LinkedHashMap<>();
        for (int slot = 0; slot < inventory.accessibleSlots(villager.getVillagerData().getLevel()); slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (!stack.isEmpty()) {
                result.merge(BuiltInRegistries.ITEM.getKey(stack.getItem()), stack.getCount(), Integer::sum);
            }
        }
        return result;
    }

    private static ItemStack saleTemplate(Villager villager, McVillagerWorkInventory inventory, ResourceLocation itemId) {
        for (int slot = 0; slot < inventory.accessibleSlots(villager.getVillagerData().getLevel()); slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (!stack.isEmpty() && BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(itemId)) {
                return stack.copy();
            }
        }
        return ItemStack.EMPTY;
    }

    private static int matchingStock(Villager villager, McVillagerWorkInventory inventory, ItemStack template) {
        if (template.isEmpty()) {
            return 0;
        }
        int total = 0;
        for (int slot = 0; slot < inventory.accessibleSlots(villager.getVillagerData().getLevel()); slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (ItemStack.isSameItemSameTags(stack, template)) {
                total += stack.getCount();
            }
        }
        return total;
    }

    private static Map<ResourceLocation, Integer> necessaryItems(Villager villager, Map<ResourceLocation, Integer> stock) {
        // This deliberately starts empty. Farmer-specific, state-dependent reserves are added with field work.
        return Map.of();
    }
}
