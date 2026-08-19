package com.rykunv.mc_more_villagers_mod;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class McVillagerPurchaseTradeGuardTest {
    @Test
    void rejectsTheTradeBeforeItsResultIsShownWhenTheVillagerCannotStoreThePurchase() {
        assertFalse(McVillagerPurchaseTradeGuard.canComplete(true, false));
    }

    @Test
    void keepsAnAlreadyPublishedOrderValidWhenTheFarmerWorkStateChanges() {
        assertFalse(McVillagerPurchaseTradeGuard.canComplete(false, true));
        assertTrue(McVillagerPurchaseTradeGuard.canComplete(true, true));
    }
}
