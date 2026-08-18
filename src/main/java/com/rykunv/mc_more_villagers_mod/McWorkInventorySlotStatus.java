package com.rykunv.mc_more_villagers_mod;

/** Client-safe presentation state for one career-inventory slot. */
public record McWorkInventorySlotStatus(int total, int reserved, int sellable, SaleMark saleMark, int itemsUntilBundle,
                                        TradeStatus tradeStatus) {
    public static McWorkInventorySlotStatus of(int total, int reserved, int bundleSize) {
        int protectedCount = Math.max(0, Math.min(total, reserved));
        int sellable = total - protectedCount;
        if (bundleSize <= 0) {
            return new McWorkInventorySlotStatus(total, protectedCount, sellable, SaleMark.NONE, 0, TradeStatus.NO_CATALOG_PRICE);
        }
        if (sellable == 0) {
            return new McWorkInventorySlotStatus(total, protectedCount, sellable, SaleMark.NONE, 0, TradeStatus.PROTECTED_ONLY);
        }
        if (sellable >= bundleSize) {
            return new McWorkInventorySlotStatus(total, protectedCount, sellable, SaleMark.EMERALD, 0, TradeStatus.SELLABLE);
        }
        return new McWorkInventorySlotStatus(total, protectedCount, sellable, SaleMark.INCOMPLETE, bundleSize - sellable, TradeStatus.INCOMPLETE_BUNDLE);
    }

    public enum SaleMark { NONE, EMERALD, INCOMPLETE }
    public enum TradeStatus { PROTECTED_ONLY, SELLABLE, INCOMPLETE_BUNDLE, NO_CATALOG_PRICE }
}
