package com.rykunv.mc_more_villagers_mod;

/** Pure rule for the farmer's dedicated working-tool storage. */
public final class McFarmerToolSlotPolicy {
    private McFarmerToolSlotPolicy() {
    }

    public static boolean canStore(boolean slotIsEmpty) {
        return slotIsEmpty;
    }
}
