package com.rykunv.mc_more_villagers_mod;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;

/** A vanilla-looking offer whose stock is atomically removed from the career inventory. */
public final class McVillagerInventorySaleOffer extends MerchantOffer {
    static final String MARKER = "mc_more_villagers_mod_inventory_sale";
    private final McVillagerWorkInventory inventory;
    private final ItemStack saleItem;
    private final int bundleSize;
    private final int accessibleSlots;
    private final long gameTime;
    private final boolean projectedVillagerExperience;
    private boolean saleCompleted;
    private boolean grantedVillagerExperience;

    public McVillagerInventorySaleOffer(McVillagerWorkInventory inventory, ItemStack saleItem,
                                       McTradePrice price, int availableBundles, int accessibleSlots, long gameTime,
                                       boolean projectedVillagerExperience) {
        super(new ItemStack(Items.EMERALD, price.emeraldPrice()), markedResult(saleItem, price.bundleSize()),
                Math.max(1, availableBundles), 0, 0.0F);
        this.inventory = inventory;
        this.saleItem = saleItem.copy();
        this.saleItem.setCount(1);
        this.bundleSize = price.bundleSize();
        this.accessibleSlots = accessibleSlots;
        this.gameTime = gameTime;
        this.projectedVillagerExperience = projectedVillagerExperience;
    }

    @Override
    public ItemStack assemble() {
        ItemStack result = super.assemble();
        result.removeTagKey(MARKER);
        return result;
    }

    @Override
    public int getXp() {
        return (saleCompleted ? grantedVillagerExperience : projectedVillagerExperience) ? 1 : 0;
    }

    @Override
    public boolean shouldRewardExp() {
        return false;
    }

    @Override
    public boolean take(ItemStack first, ItemStack second) {
        if (availableItems() < bundleSize || !super.take(first, second)) {
            return false;
        }
        int remaining = bundleSize;
        for (int slot = 0; slot < accessibleSlots && remaining > 0; slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (sameSaleItem(stack)) {
                int extracted = inventory.extractItem(slot, remaining, false).getCount();
                remaining -= extracted;
            }
        }
        inventory.saleState().scheduleRefresh(gameTime);
        if (remaining == 0) {
            grantedVillagerExperience = inventory.saleState().consumeVillagerExperienceForSale();
            saleCompleted = true;
            return true;
        }
        return false;
    }

    static boolean isMarked(MerchantOffer offer) {
        return offer.getResult().hasTag() && offer.getResult().getTag().getBoolean(MARKER);
    }

    private static ItemStack markedResult(ItemStack saleItem, int bundleSize) {
        ItemStack result = saleItem.copy();
        result.setCount(bundleSize);
        result.getOrCreateTag().putBoolean(MARKER, true);
        return result;
    }

    private int availableItems() {
        int total = 0;
        for (int slot = 0; slot < accessibleSlots; slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (sameSaleItem(stack)) {
                total += stack.getCount();
            }
        }
        return total;
    }

    private boolean sameSaleItem(ItemStack stack) {
        return ItemStack.isSameItemSameTags(stack, saleItem);
    }
}
