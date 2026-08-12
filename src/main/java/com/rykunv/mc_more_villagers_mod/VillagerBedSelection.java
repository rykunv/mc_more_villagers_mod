package com.rykunv.mc_more_villagers_mod;

import java.util.Optional;
import java.util.UUID;

public record VillagerBedSelection(UUID villagerId, long expiresAt) {
    private static final long SELECTION_DURATION_TICKS = 600L;

    public static Optional<VillagerBedSelection> select(Optional<VillagerBedSelection> currentSelection, UUID villagerId, long currentTick) {
        if (activeVillager(currentSelection, currentTick).filter(villagerId::equals).isPresent()) {
            return Optional.empty();
        }

        return Optional.of(new VillagerBedSelection(villagerId, currentTick + SELECTION_DURATION_TICKS));
    }

    public static Optional<UUID> activeVillager(Optional<VillagerBedSelection> selection, long currentTick) {
        return selection.filter(current -> currentTick < current.expiresAt()).map(VillagerBedSelection::villagerId);
    }
}
