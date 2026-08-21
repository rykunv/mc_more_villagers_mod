package com.rykunv.mc_more_villagers_mod;

import net.minecraft.ChatFormatting;

/** Per-mode colour and scoreboard-team naming for a selected villager. */
public final class McVillagerSelectionOutlineStyle {
    private McVillagerSelectionOutlineStyle() {}

    public static String teamName(VillagerAssignmentMode mode) {
        return switch (mode) {
            case FIELD -> "mc_field_selection";
            case PASTURE -> "mc_pasture_selection";
            case FISHING -> "mc_fishing_selection";
            default -> "mc_profession_selection";
        };
    }

    public static ChatFormatting color(VillagerAssignmentMode mode) {
        return switch (mode) {
            case FIELD -> ChatFormatting.YELLOW;
            case PASTURE -> ChatFormatting.GREEN;
            case FISHING -> ChatFormatting.BLUE;
            default -> ChatFormatting.AQUA;
        };
    }
}
