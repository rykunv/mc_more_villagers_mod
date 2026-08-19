package com.rykunv.mc_more_villagers_mod;

import net.minecraft.resources.ResourceLocation;

import java.util.Map;
import java.util.Optional;

/** Central registry of profession-specific reserve rules. */
public final class McVillagerWorkReservePolicies {
    private static final Map<ResourceLocation, McVillagerWorkReservePolicy> POLICIES = Map.of(
            ResourceLocation.withDefaultNamespace("farmer"), new McFarmerWorkReservePolicy(),
            ResourceLocation.withDefaultNamespace("shepherd"), new McShepherdWorkReservePolicy(),
            ResourceLocation.withDefaultNamespace("fisherman"), new McFisherWorkReservePolicy());

    private McVillagerWorkReservePolicies() {}

    public static Optional<McVillagerWorkReservePolicy> forProfession(ResourceLocation professionId) {
        return Optional.ofNullable(POLICIES.get(professionId));
    }
}
