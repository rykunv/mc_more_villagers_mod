package com.rykunv.mc_more_villagers_mod;

/** Server-side rule for modifying a villager's career inventory. */
public final class McVillagerWorkInventoryAccess {
    private McVillagerWorkInventoryAccess() {}
    public static boolean canMutate(boolean creativeMode) { return creativeMode; }
    public static boolean isSlotAccessible(int villagerLevel, int slot) {
        return slot >= 0 && slot < McVillagerWorkInventory.slotsForLevel(villagerLevel);
    }
}
