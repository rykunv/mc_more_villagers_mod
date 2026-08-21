package com.rykunv.mc_more_villagers_mod;

/** Uses a fluid-aware raycast only while assigning a fisherman's water block. */
public final class McFisherSelectionRaycastPolicy {
    private McFisherSelectionRaycastPolicy() {}

    public static boolean includeFluids(VillagerAssignmentMode mode) {
        return mode == VillagerAssignmentMode.FISHING;
    }
}
