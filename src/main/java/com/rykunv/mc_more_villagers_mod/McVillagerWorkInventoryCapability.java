package com.rykunv.mc_more_villagers_mod;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;

public final class McVillagerWorkInventoryCapability {
    public static final Capability<McVillagerWorkInventory> CAPABILITY = CapabilityManager.get(new CapabilityToken<>() {});

    private McVillagerWorkInventoryCapability() {
    }
}
