package com.rykunv.mc_more_villagers_mod;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class VillagerAssignmentModeStore {
    private final Map<UUID, VillagerAssignmentMode> modes = new HashMap<>();

    public VillagerAssignmentMode modeFor(UUID playerId) {
        return modes.getOrDefault(playerId, VillagerAssignmentMode.BED);
    }

    public void setMode(UUID playerId, VillagerAssignmentMode mode) {
        modes.put(playerId, mode);
    }

    public void remove(UUID playerId) {
        modes.remove(playerId);
    }
}
