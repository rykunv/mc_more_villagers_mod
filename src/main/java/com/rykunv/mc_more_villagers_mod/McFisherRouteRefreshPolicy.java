package com.rykunv.mc_more_villagers_mod;

/** A custom walk target has to be restored after vanilla WORK tasks are suspended. */
public final class McFisherRouteRefreshPolicy {
    private McFisherRouteRefreshPolicy() {}

    public static boolean shouldRefresh(McFisherWorkState.Phase phase) {
        return phase == McFisherWorkState.Phase.WALKING;
    }
}
