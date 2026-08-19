package com.rykunv.mc_more_villagers_mod;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class McVillagerSaleStateTest {
    @Test
    void coalescesStockChangesIntoOneTenSecondRefresh() {
        McVillagerSaleState state = new McVillagerSaleState();

        state.scheduleRefresh(1_000L);
        state.scheduleRefresh(1_050L);

        assertFalse(state.shouldRefresh(1_199L, 0L));
        assertTrue(state.shouldRefresh(1_200L, 0L));
    }

    @Test
    void refreshesAtTheStartOfANewMinecraftDay() {
        McVillagerSaleState state = new McVillagerSaleState();
        state.markRefreshed(6_000L);

        assertFalse(state.shouldRefresh(7_000L, 0L));
        assertTrue(state.shouldRefresh(24_000L, 1L));
    }

    @Test
    void awardsOneVillagerExperienceForEveryTwoSuccessfulSales() {
        McVillagerSaleState state = new McVillagerSaleState();

        assertTrue(state.consumeVillagerExperienceForSale());
        assertFalse(state.consumeVillagerExperienceForSale());
        assertTrue(state.consumeVillagerExperienceForSale());
    }

    @Test
    void previewsTheExperienceThatTheNextSaleWillAward() {
        McVillagerSaleState state = new McVillagerSaleState();

        assertTrue(state.willAwardVillagerExperienceForNextSale());
        assertTrue(state.consumeVillagerExperienceForSale());
        assertFalse(state.willAwardVillagerExperienceForNextSale());
    }
}
