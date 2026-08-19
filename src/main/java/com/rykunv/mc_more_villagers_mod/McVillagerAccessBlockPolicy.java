package com.rykunv.mc_more_villagers_mod;

/** Pure safety rules shared by the access-block server worker and its tests. */
public final class McVillagerAccessBlockPolicy {
    private McVillagerAccessBlockPolicy() {}
    public static boolean shouldOpen(boolean woodenBlock, boolean closed, boolean movingToward, boolean nearby) {
        return woodenBlock && closed && movingToward && nearby;
    }
    public static boolean shouldClose(boolean openedByVillager, boolean ownerPassed, boolean noFollowersNearby) {
        return openedByVillager && ownerPassed && noFollowersNearby;
    }
}
