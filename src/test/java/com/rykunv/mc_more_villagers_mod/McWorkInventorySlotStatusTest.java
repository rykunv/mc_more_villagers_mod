package com.rykunv.mc_more_villagers_mod;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class McWorkInventorySlotStatusTest {
    @Test
    void showsLockAndEmeraldForOneStackContainingReserveAndFullSaleBundle() {
        McWorkInventorySlotStatus status = McWorkInventorySlotStatus.of(40, 24, 8);

        assertEquals(24, status.reserved());
        assertEquals(McWorkInventorySlotStatus.SaleMark.EMERALD, status.saleMark());
    }

    @Test
    void showsGreyMarkForAnExcessTooSmallForOneSaleBundle() {
        McWorkInventorySlotStatus status = McWorkInventorySlotStatus.of(40, 24, 24);

        assertEquals(16, status.sellable());
        assertEquals(McWorkInventorySlotStatus.SaleMark.INCOMPLETE, status.saleMark());
        assertEquals(8, status.itemsUntilBundle());
    }

    @Test
    void givesEveryHoveredSlotAnExplicitTradeStatus() {
        assertEquals(McWorkInventorySlotStatus.TradeStatus.PROTECTED_ONLY,
                McWorkInventorySlotStatus.of(24, 24, 8).tradeStatus());
        assertEquals(McWorkInventorySlotStatus.TradeStatus.NO_CATALOG_PRICE,
                McWorkInventorySlotStatus.of(16, 0, 0).tradeStatus());
        assertEquals(McWorkInventorySlotStatus.TradeStatus.SELLABLE,
                McWorkInventorySlotStatus.of(16, 0, 8).tradeStatus());
    }
}
