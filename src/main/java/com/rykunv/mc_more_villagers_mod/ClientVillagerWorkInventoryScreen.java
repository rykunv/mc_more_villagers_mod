package com.rykunv.mc_more_villagers_mod;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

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
    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float tick) { renderBackground(graphics); super.render(graphics, mouseX, mouseY, tick); renderTooltip(graphics, mouseX, mouseY); }
}
