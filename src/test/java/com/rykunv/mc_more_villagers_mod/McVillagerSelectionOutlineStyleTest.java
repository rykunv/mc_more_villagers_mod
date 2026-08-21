package com.rykunv.mc_more_villagers_mod;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class McVillagerSelectionOutlineStyleTest {
    @Test
    void givesTheFishermanSelectionItsOwnBlueTeam() {
        assertEquals("mc_fishing_selection", McVillagerSelectionOutlineStyle.teamName(VillagerAssignmentMode.FISHING));
        assertEquals(net.minecraft.ChatFormatting.BLUE, McVillagerSelectionOutlineStyle.color(VillagerAssignmentMode.FISHING));
    }
}
