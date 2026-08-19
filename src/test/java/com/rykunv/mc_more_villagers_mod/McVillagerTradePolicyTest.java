package com.rykunv.mc_more_villagers_mod;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;

class McVillagerTradePolicyTest {
    @Test
    void doesNotKeepVanillaOffersAlongsideCareerInventorySales() {
        assertFalse(McVillagerTradePolicy.keepVanillaOffers());
    }
}
