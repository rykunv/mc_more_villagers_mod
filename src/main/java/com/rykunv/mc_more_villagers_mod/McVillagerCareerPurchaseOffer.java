package com.rykunv.mc_more_villagers_mod;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;

/** A server-validated order: the player supplies career input and receives emeralds. */
public final class McVillagerCareerPurchaseOffer extends MerchantOffer {
    private final Villager villager;
    private final McVillagerWorkInventory inventory;
    private final McVillagerPurchaseOrder order;
    private final McTradePrice price;
    private boolean completed;
    private boolean grantedVillagerExperience;

    public McVillagerCareerPurchaseOffer(Villager villager, McVillagerWorkInventory inventory,
                                         McVillagerPurchaseOrder order, McTradePrice price) {
        super(new ItemStack(BuiltInRegistries.ITEM.get(order.itemId()), price.bundleSize()),
                new ItemStack(Items.EMERALD, price.emeraldPrice()), order.uses(), 0, 0.0F);
        this.villager = villager;
        this.inventory = inventory;
        this.order = order;
        this.price = price;
    }

    @Override public int getXp() { return completed && grantedVillagerExperience ? 1 : 0; }
    @Override public boolean shouldRewardExp() { return false; }

    /**
     * MerchantContainer uses this method to decide whether the result slot is available.
     * Keep its criteria identical to {@link #take(ItemStack, ItemStack)}: otherwise a
     * shift-click can show client-side emeralds for a purchase rejected by the server.
     * The order is intentionally a snapshot: its live work demand may change after the
     * screen renders, but a visible vanilla trade must still be completable.
     */
    @Override
    public boolean satisfiedBy(ItemStack first, ItemStack second) {
        return McVillagerPurchaseTradeGuard.canComplete(
                acceptsExactInput(first) && second.isEmpty(), canInsert());
    }

    @Override
    public boolean take(ItemStack first, ItemStack second) {
        if (!satisfiedBy(first, second)) {
            McFarmerDiagnostics.trace(villager, "заказ на " + order.itemId() + " отклонён: неподходящий предмет или нет места");
            return false;
        }
        if (!super.take(first, second)) return false;
        if (order.hoe()) {
            inventory.storeFarmerTool(new ItemStack(BuiltInRegistries.ITEM.get(order.itemId())));
            return completePurchase();
        }
        ItemStack remaining = new ItemStack(BuiltInRegistries.ITEM.get(order.itemId()), price.bundleSize());
        int slots = inventory.accessibleSlots(villager.getVillagerData().getLevel());
        for (int slot = 0; slot < slots && !remaining.isEmpty(); slot++) remaining = inventory.insertItem(slot, remaining, false);
        if (!remaining.isEmpty()) return false;
        return completePurchase();
    }

    private boolean completePurchase() {
        inventory.saleState().scheduleRefresh(villager.level().getGameTime());
        grantedVillagerExperience = inventory.saleState().consumeVillagerExperienceForSale();
        completed = true;
        McFarmerDiagnostics.trace(villager, "заказ выполнен: " + price.bundleSize() + " x " + order.itemId());
        return true;
    }

    /** Must match vanilla MerchantOffer input matching exactly, otherwise the client and server desynchronise. */
    private boolean acceptsExactInput(ItemStack stack) {
        Item item = BuiltInRegistries.ITEM.get(order.itemId());
        return stack.is(item) && stack.getCount() >= price.bundleSize();
    }
    private boolean canInsert() {
        if (order.hoe()) return inventory.canStoreFarmerTool();
        ItemStack remaining = new ItemStack(BuiltInRegistries.ITEM.get(order.itemId()), price.bundleSize());
        int slots = inventory.accessibleSlots(villager.getVillagerData().getLevel());
        for (int slot = 0; slot < slots && !remaining.isEmpty(); slot++) remaining = inventory.insertItem(slot, remaining, true);
        return remaining.isEmpty();
    }
}
