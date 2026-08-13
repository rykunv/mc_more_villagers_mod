package com.rykunv.mc_more_villagers_mod;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;

import java.nio.file.Path;
import java.util.Comparator;
import java.util.concurrent.CompletableFuture;

public final class McItemValueDataProvider implements DataProvider {
    private final PackOutput.PathProvider pathProvider;

    public McItemValueDataProvider(PackOutput output) {
        this.pathProvider = output.createPathProvider(PackOutput.Target.DATA_PACK, "economy");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput output) {
        JsonObject root = new JsonObject();
        root.addProperty("format", 1);
        root.addProperty("minecraft_version", "1.20.1");
        root.addProperty("currency", "minecraft:emerald");
        JsonObject items = new JsonObject();
        BuiltInRegistries.ITEM.keySet().stream()
                .filter(id -> id.getNamespace().equals("minecraft"))
                .sorted(Comparator.comparing(ResourceLocation::toString))
                .forEach(id -> items.add(id.toString(), toJson(McItemValueDefaults.forItem(id))));
        root.add("items", items);
        Path path = pathProvider.json(ResourceLocation.fromNamespaceAndPath(MoreVillagersMod.MOD_ID, "item_values"));
        return DataProvider.saveStable(output, root, path);
    }

    private static JsonObject toJson(McItemValue value) {
        JsonObject json = new JsonObject();
        json.addProperty("milli_emeralds", value.milliEmeralds());
        json.addProperty("category", value.category().name());
        json.addProperty("trade_status", value.tradeStatus().name());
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
