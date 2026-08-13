package com.rykunv.mc_more_villagers_mod;

import net.minecraft.resources.ResourceLocation;

import java.util.Map;
import java.util.Set;

public final class McItemValueDefaults {
    private static final Set<String> FARMER = Set.of("farmer");
    private static final Set<String> FORBIDDEN_SUFFIXES = Set.of("_spawn_egg");
    private static final Set<String> FORBIDDEN_ITEMS = Set.of(
            "barrier", "bedrock", "command_block", "chain_command_block", "repeating_command_block",
            "command_block_minecart", "debug_stick", "jigsaw", "light", "structure_block",
            "structure_void", "knowledge_book"
    );
    private static final Map<String, Integer> FARMER_VALUES = Map.ofEntries(
            Map.entry("wheat_seeds", 63), Map.entry("beetroot_seeds", 63),
            Map.entry("melon_seeds", 94), Map.entry("pumpkin_seeds", 94),
            Map.entry("bone_meal", 250), Map.entry("wooden_hoe", 375),
            Map.entry("stone_hoe", 625), Map.entry("iron_hoe", 2_250),
            Map.entry("golden_hoe", 2_750), Map.entry("diamond_hoe", 8_250)
    );

    private McItemValueDefaults() {
    }

    public static McItemValue forItem(ResourceLocation id) {
        String path = id.getPath();
        if (!id.getNamespace().equals("minecraft") || isForbidden(path)) {
            return new McItemValue(0, McItemValueCategory.TECHNICAL, McItemTradeStatus.FORBIDDEN, Set.of());
        }
        Integer farmerValue = FARMER_VALUES.get(path);
        if (farmerValue != null) {
            return new McItemValue(farmerValue, path.endsWith("_hoe") ? McItemValueCategory.TOOL : McItemValueCategory.FARM_INPUT,
                    McItemTradeStatus.BUYABLE_BY_VILLAGER, FARMER);
        }
        return new McItemValue(defaultValue(path), defaultCategory(path), McItemTradeStatus.REFERENCE_ONLY, Set.of());
    }

    private static boolean isForbidden(String path) {
        return FORBIDDEN_ITEMS.contains(path) || FORBIDDEN_SUFFIXES.stream().anyMatch(path::endsWith);
    }

    private static int defaultValue(String path) {
        if (path.contains("netherite")) return 16_000;
        if (path.contains("diamond")) return 8_000;
        if (path.contains("emerald")) return 1_000;
        if (path.contains("gold")) return 1_500;
        if (path.contains("iron")) return 1_000;
        if (path.contains("copper")) return 500;
        if (path.contains("redstone") || path.contains("lapis") || path.contains("quartz")) return 250;
        if (path.contains("coal")) return 125;
        return 125;
    }

    private static McItemValueCategory defaultCategory(String path) {
        if (path.endsWith("_sword") || path.endsWith("_axe") || path.endsWith("_pickaxe") || path.endsWith("_shovel") || path.endsWith("_hoe")) return McItemValueCategory.TOOL;
        if (path.contains("apple") || path.contains("bread") || path.contains("stew") || path.contains("potato") || path.contains("carrot") || path.contains("beef") || path.contains("pork") || path.contains("chicken") || path.contains("mutton") || path.contains("cod") || path.contains("salmon")) return McItemValueCategory.FOOD;
        if (path.contains("diamond") || path.contains("netherite") || path.contains("elytra") || path.contains("totem")) return McItemValueCategory.RARE;
        return McItemValueCategory.RAW_MATERIAL;
    }
}
