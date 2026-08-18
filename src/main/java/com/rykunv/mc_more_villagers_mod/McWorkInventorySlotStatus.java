package com.rykunv.mc_more_villagers_mod;

/** Client-safe presentation state for one career-inventory slot. */
public record McWorkInventorySlotStatus(int total, int reserved, int sellable, SaleMark saleMark, int itemsUntilBundle) {
    public static McWorkInventorySlotStatus of(int total, int reserved, int bundleSize) {
        int protectedCount = Math.max(0, Math.min(total, reserved));
        int sellable = total - protectedCount;
        if (bundleSize <= 0 || sellable == 0) {
            return new McWorkInventorySlotStatus(total, protectedCount, sellable, SaleMark.NONE, 0);
        }
        if (sellable >= bundleSize) {
            return new McWorkInventorySlotStatus(total, protectedCount, sellable, SaleMark.EMERALD, 0);
        }
        return new McWorkInventorySlotStatus(total, protectedCount, sellable, SaleMark.INCOMPLETE, bundleSize - sellable);
    }

    public enum SaleMark { NONE, EMERALD, INCOMPLETE }
}
