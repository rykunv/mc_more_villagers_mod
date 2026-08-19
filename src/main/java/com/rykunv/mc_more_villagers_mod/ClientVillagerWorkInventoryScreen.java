package com.rykunv.mc_more_villagers_mod;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.TooltipFlag;

import java.util.ArrayList;
import java.util.List;

public final class ClientVillagerWorkInventoryScreen extends AbstractContainerScreen<McVillagerWorkInventoryMenu> {
    private static final ResourceLocation CHEST_TEXTURE = ResourceLocation.withDefaultNamespace("textures/gui/container/generic_54.png");
    private static final int ROWS = 5;
    public ClientVillagerWorkInventoryScreen(McVillagerWorkInventoryMenu menu, Inventory inventory, Component title) { super(menu, inventory, title); imageHeight = 114 + ROWS * 18; inventoryLabelY = imageHeight - 94; }
    @Override protected void renderBg(GuiGraphics graphics, float tick, int x, int y) {
        int topHeight = ROWS * 18 + 17;
        graphics.blit(CHEST_TEXTURE, leftPos, topPos, 0, 0, imageWidth, topHeight);
        graphics.blit(CHEST_TEXTURE, leftPos, topPos + topHeight, 0, 126, imageWidth, 96);
        for (int slot = 0; slot < McVillagerWorkInventory.MAX_SLOTS; slot++) {
            if (!menu.isVillagerSlotAccessible(slot)) {
                int row = slot / 9;
                int column = slot % 9;
                graphics.fill(leftPos + 8 + column * 18, topPos + 18 + row * 18,
                        leftPos + 24 + column * 18, topPos + 34 + row * 18, 0xA0000000);
            }
        }
    }
    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float tick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, tick);
        renderReserveMarkers(graphics);
    }

    @Override protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        Slot slot = hoveredSlot;
        if (slot == null || !slot.hasItem() || slot.index < 0 || slot.index >= McVillagerWorkInventory.MAX_SLOTS) {
            super.renderTooltip(graphics, mouseX, mouseY);
            return;
        }
        List<Component> tooltip = new ArrayList<>(slot.getItem().getTooltipLines(minecraft.player, TooltipFlag.Default.NORMAL));
        McWorkInventorySlotStatus status = McWorkInventorySlotStatus.of(slot.getItem().getCount(), menu.reservedInSlot(slot.index), menu.bundleSizeInSlot(slot.index));
        tooltip.add(Component.literal("Всего: " + status.total()));
        if (status.reserved() > 0) {
            tooltip.add(Component.literal("Для работы: " + status.reserved()));
        }
        switch (status.tradeStatus()) {
            case SELLABLE -> tooltip.add(Component.literal("Можно продать: " + status.sellable()));
            case INCOMPLETE_BUNDLE -> {
                tooltip.add(Component.literal("Излишек: " + status.sellable()));
                tooltip.add(Component.literal("До партии для продажи: ещё " + status.itemsUntilBundle()));
            }
            case PROTECTED_ONLY -> tooltip.add(Component.literal("Вся стопка оставлена для работы"));
            case NO_CATALOG_PRICE -> tooltip.add(Component.literal("Не продаётся: нет цены в каталоге"));
        }
        graphics.renderTooltip(font, tooltip.stream().map(Component::getVisualOrderText).toList(), mouseX, mouseY);
    }

    private void renderReserveMarkers(GuiGraphics graphics) {
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 300.0F);
        for (int index = 0; index < McVillagerWorkInventory.MAX_SLOTS; index++) {
            Slot slot = menu.slots.get(index);
            if (!slot.hasItem() || !menu.isVillagerSlotAccessible(index)) continue;
            int x = leftPos + slot.x;
            int y = topPos + slot.y;
            McWorkInventorySlotStatus status = McWorkInventorySlotStatus.of(slot.getItem().getCount(), menu.reservedInSlot(index), menu.bundleSizeInSlot(index));
            if (status.reserved() > 0) graphics.fill(x + 1, y + 1, x + 5, y + 5, 0xFFFFC84A);
            if (status.saleMark() == McWorkInventorySlotStatus.SaleMark.EMERALD) graphics.fill(x + 1, y + 11, x + 5, y + 15, 0xFF00D878);
            if (status.saleMark() == McWorkInventorySlotStatus.SaleMark.INCOMPLETE) graphics.fill(x + 2, y + 12, x + 7, y + 17, 0xFF777777);
        }
        graphics.pose().popPose();
    }
}
