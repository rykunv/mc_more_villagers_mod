package com.rykunv.mc_more_villagers_mod;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public final class McItemValueDataProvider implements DataProvider {
    private final PackOutput.PathProvider pathProvider;

    public McItemValueDataProvider(PackOutput output) {
        this.pathProvider = output.createPathProvider(PackOutput.Target.DATA_PACK, "economy");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput output) {
        Map<ResourceLocation, Integer> vanillaTradeValues = vanillaTradeValues();
        JsonObject root = new JsonObject();
        root.addProperty("format", 1);
        root.addProperty("minecraft_version", "1.20.1");
        root.addProperty("currency", "minecraft:emerald");
        JsonObject items = new JsonObject();
        BuiltInRegistries.ITEM.keySet().stream()
                .filter(id -> id.getNamespace().equals("minecraft"))
                .sorted(Comparator.comparing(ResourceLocation::toString))
                .forEach(id -> items.add(id.toString(), toJson(
                        McItemValueDefaults.forItem(id, vanillaTradeValues), vanillaTradeValues.containsKey(id))));
        root.add("items", items);
        Path path = pathProvider.json(ResourceLocation.fromNamespaceAndPath(MoreVillagersMod.MOD_ID, "item_values"));
        return DataProvider.saveStable(output, root, path);
    }

    private static Map<ResourceLocation, Integer> vanillaTradeValues() {
        Map<ResourceLocation, List<Integer>> candidates = new HashMap<>();
        for (var professionTrades : VillagerTrades.TRADES.values()) {
            for (VillagerTrades.ItemListing[] levelTrades : professionTrades.values()) {
                for (VillagerTrades.ItemListing listing : levelTrades) {
                    try {
                        MerchantOffer offer = listing.getOffer(null, RandomSource.create());
                        addDirectPrice(candidates, offer.getBaseCostA(), offer.getResult());
                    } catch (RuntimeException ignored) {
                        // Some special vanilla offers require a real villager; they are not direct item prices.
                    }
                }
            }
        }
        Map<ResourceLocation, Integer> result = new HashMap<>();
        candidates.forEach((id, prices) -> {
            prices.sort(Integer::compareTo);
            result.put(id, prices.get(prices.size() / 2));
        });
        return Map.copyOf(result);
    }

    private static void addDirectPrice(Map<ResourceLocation, List<Integer>> candidates, net.minecraft.world.item.ItemStack cost,
                                       net.minecraft.world.item.ItemStack result) {
        if (cost.is(Items.EMERALD) && !result.is(Items.EMERALD)) {
            addPrice(candidates, BuiltInRegistries.ITEM.getKey(result.getItem()), cost.getCount() * 1_000 / result.getCount());
        } else if (result.is(Items.EMERALD) && !cost.is(Items.EMERALD)) {
            addPrice(candidates, BuiltInRegistries.ITEM.getKey(cost.getItem()), result.getCount() * 1_000 / cost.getCount());
        }
    }

    private static void addPrice(Map<ResourceLocation, List<Integer>> candidates, ResourceLocation itemId, int price) {
        candidates.computeIfAbsent(itemId, ignored -> new ArrayList<>()).add(price);
    }

    private static JsonObject toJson(McItemValue value, boolean fromVanillaVillagerTrade) {
        JsonObject json = new JsonObject();
        json.addProperty("milli_emeralds", value.milliEmeralds());
        json.addProperty("category", value.category().name());
        json.addProperty("trade_status", value.tradeStatus().name());
        json.addProperty("price_source", value.tradeStatus() == McItemTradeStatus.BUYABLE_BY_VILLAGER ? "FARMER_STARTER"
                : fromVanillaVillagerTrade ? "VANILLA_VILLAGER_TRADE" : "DERIVED");
        JsonArray buyers = new JsonArray();
        value.buyerProfessions().stream().sorted().forEach(buyers::add);
        json.add("buyer_professions", buyers);
        return json;
    }

    @Override
    public String getName() {
        return "mc_more_villagers_mod item value catalog";
    }
}
