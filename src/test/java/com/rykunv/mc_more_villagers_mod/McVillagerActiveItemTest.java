package com.rykunv.mc_more_villagers_mod;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class McVillagerActiveItemTest {
    @Test
    void choosesTheOnlyNonEmptyAccessibleSlotAndHandlesAnEmptyInventory() {
        assertEquals(2, McVillagerActiveItem.chooseSlot(new boolean[]{false, false, true, false}, 0));
        assertEquals(-1, McVillagerActiveItem.chooseSlot(new boolean[]{false, false, false}, 0));
    }
}
