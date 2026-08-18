package com.rykunv.mc_more_villagers_mod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class ClientFarmerCropConfirmationScreen extends Screen {
    private final MoreVillagersNetwork.FarmerCropProposalPacket proposal;
    private boolean resolved;

    private ClientFarmerCropConfirmationScreen(MoreVillagersNetwork.FarmerCropProposalPacket proposal) {
        super(Component.literal("Сменить культуру?"));
        this.proposal = proposal;
    }

    public static void open(MoreVillagersNetwork.FarmerCropProposalPacket proposal) {
        Minecraft.getInstance().setScreen(new ClientFarmerCropConfirmationScreen(proposal));
    }

    @Override protected void init() {
        addRenderableWidget(Button.builder(Component.literal("Сменить"), button -> resolve(true)).bounds(width / 2 - 105, height / 2 + 48, 100, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Отмена"), button -> resolve(false)).bounds(width / 2 + 5, height / 2 + 48, 100, 20).build());
    }

    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        int center = width / 2;
        int top = height / 2 - 54;
        graphics.drawCenteredString(font, title, center, top, 0xFFFFFF);
        graphics.drawCenteredString(font, "Новая культура: " + proposal.cropName(), center, top + 19, 0xE0E0E0);
        graphics.drawCenteredString(font, "Зрелые старые растения будут собраны без повторной посадки.", center, top + 32, 0xFFAAAA);
        graphics.drawCenteredString(font, "Незрелые растения останутся расти.", center, top + 42, 0xFFAAAA);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override public boolean shouldCloseOnEsc() { return true; }
    @Override public void onClose() { resolve(false); }

    private void resolve(boolean confirmed) {
        if (resolved) return;
        resolved = true;
        MoreVillagersNetwork.CHANNEL.sendToServer(new MoreVillagersNetwork.ResolveFarmerCropProposalPacket(confirmed));
        Minecraft.getInstance().setScreen(null);
    }
}
