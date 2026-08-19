package com.rykunv.mc_more_villagers_mod;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.ItemStack;

/** Rules for the hoe a farmer may use at the current profession level. */
public final class McFarmerToolProgression {
    private McFarmerToolProgression() {}

    public static int maxHoeTier(int villagerLevel) {
        return Math.max(1, Math.min(5, villagerLevel));
    }

    public static boolean isHoeAllowed(int villagerLevel, ResourceLocation hoeId) {
        return hoeTier(hoeId) <= maxHoeTier(villagerLevel);
    }

    public static boolean isUsableHoe(int villagerLevel, ItemStack stack) {
        return stack.getItem() instanceof HoeItem
                && stack.getDamageValue() < stack.getMaxDamage()
                && isHoeAllowed(villagerLevel, BuiltInRegistries.ITEM.getKey(stack.getItem()));
    }

    /** Prefers the tool with the shortest visible tilling delay; equal values keep slot order. */
    public static int selectionPriority(ResourceLocation hoeId) {
        if (hoeId.equals(ResourceLocation.withDefaultNamespace("wooden_hoe"))) return 1;
        if (hoeId.equals(ResourceLocation.withDefaultNamespace("stone_hoe"))) return 2;
        if (hoeId.equals(ResourceLocation.withDefaultNamespace("iron_hoe"))) return 3;
        if (hoeId.equals(ResourceLocation.withDefaultNamespace("golden_hoe"))
                || hoeId.equals(ResourceLocation.withDefaultNamespace("diamond_hoe"))) return 4;
        if (hoeId.equals(ResourceLocation.withDefaultNamespace("netherite_hoe"))) return 5;
        return 0;
    }

    public static int hoeTier(ResourceLocation hoeId) {
        if (hoeId.equals(ResourceLocation.withDefaultNamespace("wooden_hoe"))) return 1;
        if (hoeId.equals(ResourceLocation.withDefaultNamespace("stone_hoe"))
                || hoeId.equals(ResourceLocation.withDefaultNamespace("golden_hoe"))) return 2;
        if (hoeId.equals(ResourceLocation.withDefaultNamespace("iron_hoe"))) return 3;
        if (hoeId.equals(ResourceLocation.withDefaultNamespace("diamond_hoe"))) return 4;
        if (hoeId.equals(ResourceLocation.withDefaultNamespace("netherite_hoe"))) return 5;
        return Integer.MAX_VALUE;
    }
}
