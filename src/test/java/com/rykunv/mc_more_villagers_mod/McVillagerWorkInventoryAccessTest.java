package com.rykunv.mc_more_villagers_mod;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class McVillagerWorkInventoryAccessTest {
    @Test
    void permitsMutatingTheVillagerInventoryOnlyForCreativePlayers() {
        assertTrue(McVillagerWorkInventoryAccess.canMutate(true));
        assertFalse(McVillagerWorkInventoryAccess.canMutate(false));
    }

    @Test
    void exposesOnlySlotsUnlockedByTheVillagerLevel() {
        assertTrue(McVillagerWorkInventoryAccess.isSlotAccessible(1, 8));
        assertFalse(McVillagerWorkInventoryAccess.isSlotAccessible(1, 9));
        assertTrue(McVillagerWorkInventoryAccess.isSlotAccessible(5, 44));
    }
}
