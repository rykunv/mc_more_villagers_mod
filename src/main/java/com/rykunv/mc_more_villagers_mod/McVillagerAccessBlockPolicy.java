package com.rykunv.mc_more_villagers_mod;

/** Pure safety rules shared by the access-block server worker and its tests. */
public final class McVillagerAccessBlockPolicy {
    private McVillagerAccessBlockPolicy() {}
    /** A passage is touched only when vanilla navigation is currently crossing its node. */
    public static boolean shouldOpen(boolean accessBlockOnCurrentPath, boolean closed) {
        return accessBlockOnCurrentPath && closed;
    }
    /** Mirrors vanilla door cleanup: it must be off the owner's two active nodes and unused by followers. */
    public static boolean shouldClose(boolean openedByVillager, boolean stillOnOwnerPath, boolean followerUsesPassage) {
        return openedByVillager && !stillOnOwnerPath && !followerUsesPassage;
    }
}
