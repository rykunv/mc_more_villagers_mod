package com.rykunv.mc_more_villagers_mod;

import net.minecraft.resources.ResourceLocation;

import java.util.Map;
import java.util.Optional;

/**
 * Read-only view of the item value data used when a villager creates a purchase order.
 */
public final class McItemValueCatalog {
    private final Map<ResourceLocation, McItemValue> values;

    public McItemValueCatalog(Map<ResourceLocation, McItemValue> values) {
        this.values = Map.copyOf(values);
    }

    public Optional<McItemValue> find(ResourceLocation itemId) {
        return Optional.ofNullable(values.get(itemId));
    }

    public boolean canBuy(ResourceLocation itemId, String profession) {
        return find(itemId)
                .filter(value -> value.tradeStatus() == McItemTradeStatus.BUYABLE_BY_VILLAGER)
                .filter(value -> value.buyerProfessions().contains(profession))
                .isPresent();
    }
}
