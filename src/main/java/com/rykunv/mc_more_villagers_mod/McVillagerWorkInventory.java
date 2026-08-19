package com.rykunv.mc_more_villagers_mod;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.ItemStackHandler;

import java.util.Optional;

/** Persistent career inventory kept separately from the villager's vanilla food inventory. */
public final class McVillagerWorkInventory extends ItemStackHandler {
    public static final int MAX_SLOTS = 45;
    private final McVillagerSaleState saleState = new McVillagerSaleState();
    private McFarmerField farmerField;
    private McFarmerCrop farmerCrop;
    private McFarmerCrop retiringFarmerCrop;
    private McFarmerWorkState farmerWorkState;
    private McShepherdPasture shepherdPasture;
    private McShepherdWorkState shepherdWorkState;
    private McFisherFishingSpot fisherFishingSpot;
    private McFisherWorkState fisherWorkState;
    private ItemStack farmerTool = ItemStack.EMPTY;
    private long revision;

    public McVillagerWorkInventory() {
        super(MAX_SLOTS);
    }

    public static int slotsForLevel(int level) {
        int normalizedLevel = Math.max(1, Math.min(5, level));
        return normalizedLevel * 9;
    }

    public int accessibleSlots(int villagerLevel) {
        return slotsForLevel(villagerLevel);
    }

    static int compactionSourceStart(int villagerLevel) {
        return slotsForLevel(villagerLevel);
    }

    /** Moves what fits from newly locked rows into the currently usable rows without deleting overflow. */
    public void compactForLevel(int villagerLevel) {
        int accessibleSlots = compactionSourceStart(villagerLevel);
        for (int sourceSlot = accessibleSlots; sourceSlot < getSlots(); sourceSlot++) {
            ItemStack remaining = getStackInSlot(sourceSlot).copy();
            if (remaining.isEmpty()) {
                continue;
            }
            for (int targetSlot = 0; targetSlot < accessibleSlots && !remaining.isEmpty(); targetSlot++) {
                remaining = insertItem(targetSlot, remaining, false);
            }
            if (remaining.getCount() != getStackInSlot(sourceSlot).getCount()) {
                setStackInSlot(sourceSlot, remaining);
            }
        }
    }

    public McVillagerSaleState saleState() {
        return saleState;
    }

    public Optional<McFarmerField> farmerField() {
        return Optional.ofNullable(farmerField);
    }

    public void setFarmerField(McFarmerField farmerField) {
        this.farmerField = farmerField;
    }
    public Optional<McFarmerCrop> farmerCrop() { return Optional.ofNullable(farmerCrop); }
    public void setFarmerCrop(McFarmerCrop farmerCrop) {
        if (this.farmerCrop != null && this.farmerCrop != farmerCrop) retiringFarmerCrop = this.farmerCrop;
        this.farmerCrop = farmerCrop;
    }
    public Optional<McFarmerCrop> retiringFarmerCrop() { return Optional.ofNullable(retiringFarmerCrop); }
    public void clearRetiringFarmerCrop() { retiringFarmerCrop = null; }
    public Optional<McFarmerWorkState> farmerWorkState() { return Optional.ofNullable(farmerWorkState); }
    public void setFarmerWorkState(McFarmerWorkState state) { farmerWorkState = state; }
    public void clearFarmerWorkState() { farmerWorkState = null; }
    public Optional<McShepherdPasture> shepherdPasture() { return Optional.ofNullable(shepherdPasture); }
    public void setShepherdPasture(McShepherdPasture pasture) { shepherdPasture = pasture; revision++; }
    public Optional<McShepherdWorkState> shepherdWorkState() { return Optional.ofNullable(shepherdWorkState); }
    public void setShepherdWorkState(McShepherdWorkState state) { shepherdWorkState = state; }
    public void clearShepherdWorkState() { shepherdWorkState = null; }
    public Optional<McFisherFishingSpot> fisherFishingSpot() { return Optional.ofNullable(fisherFishingSpot); }
    public void setFisherFishingSpot(McFisherFishingSpot spot) { fisherFishingSpot = spot; fisherWorkState = null; revision++; }
    public Optional<McFisherWorkState> fisherWorkState() { return Optional.ofNullable(fisherWorkState); }
    public void setFisherWorkState(McFisherWorkState state) { fisherWorkState = state; }
    public void clearFisherWorkState() { fisherWorkState = null; }
    /** Moves a tool saved by versions with the temporary dedicated tool slot into the visible grid. */
    public void migrateFarmerToolToInventory(int villagerLevel) {
        if (farmerTool.isEmpty()) return;
        ItemStack remaining = farmerTool;
        for (int slot = 0; slot < accessibleSlots(villagerLevel) && !remaining.isEmpty(); slot++) {
            remaining = insertItem(slot, remaining, false);
        }
        if (remaining.isEmpty()) {
            farmerTool = ItemStack.EMPTY;
            revision++;
        }
    }

    public long revision() {
        return revision;
    }

    @Override
    protected void onContentsChanged(int slot) {
        revision++;
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = super.serializeNBT();
        tag.put("McVillagerSaleState", saleState.serializeNBT());
        if (farmerField != null) {
            CompoundTag field = new CompoundTag();
            field.putInt("MinX", farmerField.minX());
            field.putInt("MaxX", farmerField.maxX());
            field.putInt("MinY", farmerField.minY());
            field.putInt("MaxY", farmerField.maxY());
            field.putInt("MinZ", farmerField.minZ());
            field.putInt("MaxZ", farmerField.maxZ());
            tag.put("McFarmerField", field);
        }
        if (farmerCrop != null) tag.putString("McFarmerCrop", farmerCrop.id().toString());
        if (retiringFarmerCrop != null) tag.putString("McRetiringFarmerCrop", retiringFarmerCrop.id().toString());
        if (farmerWorkState != null) tag.put("McFarmerWorkState", farmerWorkState.serializeNBT());
        if (shepherdPasture != null) {
            CompoundTag pasture = new CompoundTag();
            pasture.putInt("MinX", shepherdPasture.minX()); pasture.putInt("MaxX", shepherdPasture.maxX());
            pasture.putInt("MinY", shepherdPasture.minY()); pasture.putInt("MaxY", shepherdPasture.maxY());
            pasture.putInt("MinZ", shepherdPasture.minZ()); pasture.putInt("MaxZ", shepherdPasture.maxZ());
            tag.put("McShepherdPasture", pasture);
        }
        if (fisherFishingSpot != null) {
            CompoundTag spot = new CompoundTag();
            spot.putString("Dimension", fisherFishingSpot.dimensionId());
            spot.putLong("Water", fisherFishingSpot.water().asLong());
            tag.put("McFisherFishingSpot", spot);
        }
        if (!farmerTool.isEmpty()) tag.put("McFarmerTool", farmerTool.save(new CompoundTag()));
        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        super.deserializeNBT(tag);
        if (tag.contains("McVillagerSaleState")) {
            saleState.deserializeNBT(tag.getCompound("McVillagerSaleState"));
        }
        farmerField = tag.contains("McFarmerField") ? readFarmerField(tag.getCompound("McFarmerField")) : null;
        farmerCrop = readCrop(tag, "McFarmerCrop");
        retiringFarmerCrop = readCrop(tag, "McRetiringFarmerCrop");
        farmerWorkState = tag.contains("McFarmerWorkState") ? McFarmerWorkState.fromNbt(tag.getCompound("McFarmerWorkState")).orElse(null) : null;
        shepherdPasture = tag.contains("McShepherdPasture") ? readShepherdPasture(tag.getCompound("McShepherdPasture")) : null;
        fisherFishingSpot = tag.contains("McFisherFishingSpot") ? readFisherFishingSpot(tag.getCompound("McFisherFishingSpot")) : null;
        // Work actions are transient. Rechecking the world after a load prevents duplicate effects.
        shepherdWorkState = null;
        fisherWorkState = null;
        farmerTool = tag.contains("McFarmerTool") ? ItemStack.of(tag.getCompound("McFarmerTool")) : ItemStack.EMPTY;
    }

    private static McFarmerCrop readCrop(CompoundTag tag, String key) {
        if (!tag.contains(key)) return null;
        net.minecraft.resources.ResourceLocation id = net.minecraft.resources.ResourceLocation.tryParse(tag.getString(key));
        return id == null ? null : McFarmerCrop.fromId(id).orElse(null);
    }

    private static McFarmerField readFarmerField(CompoundTag tag) {
        int minY = tag.contains("MinY") ? tag.getInt("MinY") : 0;
        int maxY = tag.contains("MaxY") ? tag.getInt("MaxY") : 255;
        return new McFarmerField(tag.getInt("MinX"), tag.getInt("MaxX"), minY, maxY,
                tag.getInt("MinZ"), tag.getInt("MaxZ"));
    }
    private static McShepherdPasture readShepherdPasture(CompoundTag tag) {
        return new McShepherdPasture(tag.getInt("MinX"), tag.getInt("MaxX"), tag.getInt("MinY"), tag.getInt("MaxY"), tag.getInt("MinZ"), tag.getInt("MaxZ"));
    }
    private static McFisherFishingSpot readFisherFishingSpot(CompoundTag tag) {
        return tag.contains("Dimension") && tag.contains("Water") ? new McFisherFishingSpot(tag.getString("Dimension"), BlockPos.of(tag.getLong("Water"))) : null;
    }
}
