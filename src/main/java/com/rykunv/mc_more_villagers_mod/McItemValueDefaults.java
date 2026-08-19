package com.rykunv.mc_more_villagers_mod;

import net.minecraft.resources.ResourceLocation;

import java.util.Map;
import java.util.Set;

public final class McItemValueDefaults {
    private static final Set<String> FARMER = Set.of("farmer");
    private static final Set<String> FORBIDDEN_SUFFIXES = Set.of("_spawn_egg");
    private static final Set<String> FORBIDDEN_ITEMS = Set.of(
            "air", "barrier", "bedrock", "command_block", "chain_command_block", "repeating_command_block",
            "command_block_minecart", "debug_stick", "jigsaw", "light", "structure_block",
            "structure_void", "knowledge_book"
    );
    private static final Map<String, Integer> FARMER_VALUES = Map.ofEntries(
            Map.entry("wheat_seeds", 63), Map.entry("beetroot_seeds", 63), Map.entry("carrot", 63), Map.entry("potato", 63),
            Map.entry("melon_seeds", 94), Map.entry("pumpkin_seeds", 94),
            Map.entry("bone_meal", 250), Map.entry("wooden_hoe", 375),
            Map.entry("stone_hoe", 625), Map.entry("iron_hoe", 2_250),
            Map.entry("golden_hoe", 2_750), Map.entry("diamond_hoe", 8_250), Map.entry("netherite_hoe", 256_032)
    );

    private McItemValueDefaults() {
    }

    public static McItemValue forItem(ResourceLocation id) {
        return forItem(id, Map.of());
    }

    public static McItemValue forItem(ResourceLocation id, Map<ResourceLocation, Integer> vanillaTradeValues) {
        String path = id.getPath();
        if (!id.getNamespace().equals("minecraft") || isForbidden(path)) {
            return new McItemValue(0, McItemValueCategory.TECHNICAL, McItemTradeStatus.FORBIDDEN, Set.of());
        }
        Integer farmerValue = FARMER_VALUES.get(path);
        if (farmerValue != null) {
            return new McItemValue(farmerValue, path.endsWith("_hoe") ? McItemValueCategory.TOOL : McItemValueCategory.FARM_INPUT,
                    McItemTradeStatus.BUYABLE_BY_VILLAGER, FARMER);
        }
        int value = vanillaTradeValues.getOrDefault(id, defaultValue(path));
        return new McItemValue(value, defaultCategory(path), McItemTradeStatus.REFERENCE_ONLY, Set.of());
    }

    private static boolean isForbidden(String path) {
        return FORBIDDEN_ITEMS.contains(path) || FORBIDDEN_SUFFIXES.stream().anyMatch(path::endsWith);
    }

    private static int defaultValue(String path) {
        if (path.endsWith("_sword") || path.endsWith("_pickaxe") || path.endsWith("_axe") || path.endsWith("_shovel") || path.endsWith("_hoe")) return toolValue(path);
        if (path.contains("helmet") || path.contains("chestplate") || path.contains("leggings") || path.contains("boots")) return armorValue(path);
        if (path.contains("netherite")) return 128_000;
        if (path.contains("ancient_debris")) return 32_000;
        if (path.contains("diamond")) return 16_000;
        if (path.contains("elytra") || path.contains("dragon") || path.contains("totem")) return 32_000;
        if (path.contains("shulker") || path.contains("heart_of_the_sea")) return 12_000;
        if (path.contains("ender_pearl") || path.contains("blaze_rod") || path.contains("wither_skeleton")) return 2_000;
        if (path.contains("obsidian")) return 1_000;
        if (path.contains("beacon")) return 64_000;
        if (path.contains("conduit")) return 24_000;
        if (path.contains("anvil")) return 9_750;
        if (path.contains("enchanting_table")) return 16_000;
        if (path.contains("ender_chest")) return 8_000;
        if (path.contains("respawn_anchor")) return 16_000;
        if (path.contains("lodestone")) return 32_000;
        if (path.contains("emerald")) return 1_000;
        if (path.contains("gold")) return 333;
        if (path.contains("iron")) return 250;
        if (path.contains("copper")) return 125;
        if (path.contains("redstone") || path.contains("lapis") || path.contains("quartz")) return 125;
        if (path.contains("coal")) return 63;
        if (path.contains("amethyst") || path.contains("echo_shard")) return 500;
        if (path.contains("slime") || path.contains("leather") || path.contains("honey")) return 125;
        if (path.contains("rail")) return path.contains("powered") || path.contains("detector") || path.contains("activator") ? 500 : 125;
        if (path.contains("piston") || path.contains("observer") || path.contains("dispenser") || path.contains("dropper") || path.contains("hopper")) return 1_000;
        if (path.contains("minecart")) return 1_250;
        if (path.contains("boat") || path.contains("raft")) return path.contains("chest") ? 250 : 125;
        if (path.contains("bucket")) return 750;
        if (path.contains("shield")) return 375;
        if (path.contains("crossbow") || path.contains("bow")) return 250;
        if (path.contains("book") || path.contains("bookshelf") || path.contains("lectern")) return path.contains("bookshelf") ? 375 : 125;
        if (path.contains("furnace") || path.contains("smoker") || path.contains("blast_furnace")) return path.contains("blast") ? 1_250 : 250;
        if (path.contains("chest") || path.contains("barrel")) return 250;
        if (path.contains("wool") || path.contains("dye") || path.contains("terracotta")) return 63;
        if (isWooden(path)) return woodenValue(path);
        if (path.contains("cobblestone") || path.contains("stone") || path.contains("deepslate")) return 31;
        if (path.contains("sand") || path.contains("dirt") || path.contains("gravel") || path.contains("clay")) return 16;
        if (path.contains("bread") || path.contains("cookie") || path.contains("stew") || path.contains("cooked_") || path.contains("golden_apple")) return 250;
        if (path.contains("apple") || path.contains("carrot") || path.contains("potato") || path.contains("beef") || path.contains("pork") || path.contains("chicken") || path.contains("mutton") || path.contains("cod") || path.contains("salmon")) return 125;
        if (path.contains("seeds") || path.contains("sapling") || path.contains("flower")) return 31;
        return 63;
    }

    private static boolean isWooden(String path) {
        return path.contains("oak") || path.contains("spruce") || path.contains("birch") || path.contains("jungle")
                || path.contains("acacia") || path.contains("dark_oak") || path.contains("mangrove")
                || path.contains("cherry") || path.contains("bamboo") || path.contains("crimson")
                || path.contains("warped") || path.contains("wooden") || path.contains("planks") || path.contains("stick");
    }

    private static int woodenValue(String path) {
        if (path.contains("log") || path.contains("wood") || path.contains("stem") || path.contains("hyphae")) return 31;
        if (path.contains("planks")) return 8;
        if (path.contains("slab")) return 4;
        if (path.contains("stairs")) return 12;
        if (path.contains("door") || path.contains("trapdoor")) return 25;
        if (path.contains("fence_gate")) return 50;
        if (path.contains("fence")) return 25;
        if (path.contains("sign")) return 37;
        if (path.contains("button")) return 4;
        if (path.contains("pressure_plate")) return 16;
        return 16;
    }

    private static int toolValue(String path) {
        int material = materialValue(path);
        return material * (path.endsWith("_axe") || path.endsWith("_pickaxe") ? 3 : 2) + 32;
    }

    private static int armorValue(String path) {
        int material = materialValue(path);
        if (path.contains("chestplate")) return material * 8;
        if (path.contains("leggings")) return material * 7;
        if (path.contains("helmet")) return material * 5;
        return material * 4;
    }

    private static int materialValue(String path) {
        if (path.contains("netherite")) return 128_000;
        if (path.contains("diamond")) return 16_000;
        if (path.contains("golden")) return 333;
        if (path.contains("iron")) return 250;
        if (path.contains("stone")) return 31;
        return 16;
    }

    private static McItemValueCategory defaultCategory(String path) {
        if (path.endsWith("_sword") || path.endsWith("_axe") || path.endsWith("_pickaxe") || path.endsWith("_shovel") || path.endsWith("_hoe")) return McItemValueCategory.TOOL;
        if (path.contains("apple") || path.contains("bread") || path.contains("stew") || path.contains("potato") || path.contains("carrot") || path.contains("beef") || path.contains("pork") || path.contains("chicken") || path.contains("mutton") || path.contains("cod") || path.contains("salmon")) return McItemValueCategory.FOOD;
        if (path.contains("diamond") || path.contains("netherite") || path.contains("elytra") || path.contains("totem")) return McItemValueCategory.RARE;
        return McItemValueCategory.RAW_MATERIAL;
    }
}
