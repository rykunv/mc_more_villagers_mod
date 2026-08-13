package com.rykunv.mc_more_villagers_mod;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class McVillagerSaleEligibilityTest {
    @Test
    void allowsPricedItemsWithTheirOwnStateSuchAsToolDurability() {
        assertTrue(McVillagerSaleEligibility.canSell(true, true, 1, new McTradePrice(1, 395)));
    }
}
