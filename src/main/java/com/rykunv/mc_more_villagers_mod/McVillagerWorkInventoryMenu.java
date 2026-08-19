package com.rykunv.mc_more_villagers_mod;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;

import java.util.function.IntFunction;

public final class McVillagerWorkInventoryMenu extends AbstractContainerMenu {
    private final boolean editable;
    private final int villagerLevel;
    private final DataSlot[] reservedBySlot = new DataSlot[McVillagerWorkInventory.MAX_SLOTS];
    private final DataSlot[] bundleSizeBySlot = new DataSlot[McVillagerWorkInventory.MAX_SLOTS];

    public McVillagerWorkInventoryMenu(int id, Inventory playerInventory, IItemHandler villagerInventory, boolean editable, int villagerLevel,
                                       IntFunction<Integer> reservedProvider, IntFunction<Integer> bundleSizeProvider) {
        super(MoreVillagersMod.VILLAGER_WORK_INVENTORY_MENU.get(), id);
        this.editable = editable;
        this.villagerLevel = villagerLevel;
        for (int slot = 0; slot < McVillagerWorkInventory.MAX_SLOTS; slot++) {
            int trackedSlot = slot;
            reservedBySlot[slot] = addDataSlot(reservedProvider == null ? DataSlot.standalone() : trackedValue(() -> reservedProvider.apply(trackedSlot)));
            bundleSizeBySlot[slot] = addDataSlot(bundleSizeProvider == null ? DataSlot.standalone() : trackedValue(() -> bundleSizeProvider.apply(trackedSlot)));
        }
        for (int row = 0; row < 5; row++) for (int column = 0; column < 9; column++) {
            int slot = row * 9 + column;
            addSlot(new SlotItemHandler(villagerInventory, slot, 8 + column * 18, 18 + row * 18) {
                @Override public boolean mayPlace(ItemStack stack) { return McVillagerWorkInventoryMenu.this.editable && isVillagerSlotAccessible(slot); }
                @Override public boolean mayPickup(Player player) { return McVillagerWorkInventoryMenu.this.editable && isVillagerSlotAccessible(slot); }
            });
        }
        for (int row = 0; row < 3; row++) for (int column = 0; column < 9; column++) addSlot(new Slot(playerInventory, column + row * 9 + 9, 8 + column * 18, 122 + row * 18));
        for (int column = 0; column < 9; column++) addSlot(new Slot(playerInventory, column, 8 + column * 18, 180));
    }

    public static McVillagerWorkInventoryMenu fromNetwork(int id, Inventory playerInventory, FriendlyByteBuf buffer) {
        boolean editable = buffer.readBoolean();
        int level = buffer.readVarInt();
        return new McVillagerWorkInventoryMenu(id, playerInventory, new net.minecraftforge.items.ItemStackHandler(McVillagerWorkInventory.MAX_SLOTS), editable, level, null, null);
    }

    public boolean isVillagerSlotAccessible(int slot) { return McVillagerWorkInventoryAccess.isSlotAccessible(villagerLevel, slot); }
    public int reservedInSlot(int slot) { return slot >= 0 && slot < reservedBySlot.length ? reservedBySlot[slot].get() : 0; }
    public int bundleSizeInSlot(int slot) { return slot >= 0 && slot < bundleSizeBySlot.length ? bundleSizeBySlot[slot].get() : 0; }

    private static DataSlot trackedValue(java.util.function.IntSupplier supplier) {
        return new DataSlot() {
            @Override public int get() { return supplier.getAsInt(); }
            @Override public void set(int value) { }
        };
    }

    @Override public boolean stillValid(Player player) { return true; }
    @Override public ItemStack quickMoveStack(Player player, int index) {
        if (!McVillagerWorkInventoryAccess.canMutate(player.getAbilities().instabuild) || index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot source = slots.get(index);
        if (!source.hasItem()) return ItemStack.EMPTY;
        ItemStack original = source.getItem();
        ItemStack moved = original.copy();
        if (index < McVillagerWorkInventory.MAX_SLOTS) {
            if (!isVillagerSlotAccessible(index)) return ItemStack.EMPTY;
            if (!moveItemStackTo(original, McVillagerWorkInventory.MAX_SLOTS, slots.size(), true)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(original, 0, McVillagerWorkInventory.slotsForLevel(villagerLevel), false)) {
            return ItemStack.EMPTY;
        }
        if (original.isEmpty()) source.set(ItemStack.EMPTY); else source.setChanged();
        return moved;
    }
    @Override public void clicked(int slotId, int dragType, net.minecraft.world.inventory.ClickType clickType, Player player) {
        if (slotId >= 0 && slotId < McVillagerWorkInventory.MAX_SLOTS
                && (!McVillagerWorkInventoryAccess.canMutate(player.getAbilities().instabuild) || !isVillagerSlotAccessible(slotId))) return;
        super.clicked(slotId, dragType, clickType, player);
    }
    @Override public boolean canDragTo(Slot slot) { return editable && (!(slot instanceof SlotItemHandler) || isVillagerSlotAccessible(slots.indexOf(slot))); }
}
