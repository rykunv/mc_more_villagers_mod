package com.rykunv.mc_more_villagers_mod;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.INBTSerializable;
import net.minecraftforge.common.util.LazyOptional;

import javax.annotation.Nullable;

public final class McVillagerWorkInventoryProvider implements ICapabilityProvider, INBTSerializable<CompoundTag> {
    private final McVillagerWorkInventory inventory = new McVillagerWorkInventory();
    private final LazyOptional<McVillagerWorkInventory> holder = LazyOptional.of(() -> inventory);

    @Override
    public <T> LazyOptional<T> getCapability(net.minecraftforge.common.capabilities.Capability<T> capability, @Nullable Direction side) {
        return capability == McVillagerWorkInventoryCapability.CAPABILITY ? holder.cast() : LazyOptional.empty();
    }

    @Override public CompoundTag serializeNBT() { return inventory.serializeNBT(); }
    @Override public void deserializeNBT(CompoundTag tag) { inventory.deserializeNBT(tag); }
}
