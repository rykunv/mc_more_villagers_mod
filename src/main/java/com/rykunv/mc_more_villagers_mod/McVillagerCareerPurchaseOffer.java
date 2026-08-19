package com.rykunv.mc_more_villagers_mod;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;

import java.util.function.BooleanSupplier;

/** A server-validated order: the player supplies career input and receives emeralds. */
public final class McVillagerCareerPurchaseOffer extends MerchantOffer {
    private final Villager villager;
    private final McVillagerWorkInventory inventory;
    private final McVillagerPurchaseOrder order;
    private final McTradePrice price;
    private final BooleanSupplier remainsNeeded;
    private boolean completed;
    private boolean grantedVillagerExperience;

    public McVillagerCareerPurchaseOffer(Villager villager, McVillagerWorkInventory inventory,
                                         McVillagerPurchaseOrder order, McTradePrice price,
                                         BooleanSupplier remainsNeeded) {
        super(new ItemStack(BuiltInRegistries.ITEM.get(order.itemId()), price.bundleSize()),
                new ItemStack(Items.EMERALD, price.emeraldPrice()), order.uses(), 0, 0.0F);
        this.villager = villager;
        this.inventory = inventory;
        this.order = order;
        this.price = price;
        this.remainsNeeded = remainsNeeded;
    }

    @Override public int getXp() { return completed && grantedVillagerExperience ? 1 : 0; }
    @Override public boolean shouldRewardExp() { return false; }

    @Override
    public boolean take(ItemStack first, ItemStack second) {
        if (!remainsNeeded.getAsBoolean() || !acceptsExactInput(first) || !canInsert()) {
            McFarmerDiagnostics.trace(villager, "заказ на " + order.itemId() + " отклонён: состояние изменилось или нет места");
            return false;
        }
        if (!super.take(first, second)) return false;
        ItemStack remaining = new ItemStack(BuiltInRegistries.ITEM.get(order.itemId()), price.bundleSize());
        int slots = inventory.accessibleSlots(villager.getVillagerData().getLevel());
        for (int slot = 0; slot < slots && !remaining.isEmpty(); slot++) remaining = inventory.insertItem(slot, remaining, false);
        if (!remaining.isEmpty()) return false;
        inventory.saleState().scheduleRefresh(villager.level().getGameTime());
        grantedVillagerExperience = inventory.saleState().consumeVillagerExperienceForSale();
        completed = true;
        McFarmerDiagnostics.trace(villager, "заказ выполнен: " + price.bundleSize() + " x " + order.itemId());
        return true;
    }

    private boolean acceptsExactInput(ItemStack stack) {
        Item item = BuiltInRegistries.ITEM.get(order.itemId());
        return stack.is(item) && stack.getCount() >= price.bundleSize() && !stack.hasTag() && stack.getDamageValue() == 0;
    }
    private boolean canInsert() {
        ItemStack remaining = new ItemStack(BuiltInRegistries.ITEM.get(order.itemId()), price.bundleSize());
        int slots = inventory.accessibleSlots(villager.getVillagerData().getLevel());
        for (int slot = 0; slot < slots && !remaining.isEmpty(); slot++) remaining = inventory.insertItem(slot, remaining, true);
        return remaining.isEmpty();
    }
}
