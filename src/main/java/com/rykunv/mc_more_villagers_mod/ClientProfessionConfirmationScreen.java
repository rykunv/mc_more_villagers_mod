package com.rykunv.mc_more_villagers_mod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class ClientProfessionConfirmationScreen extends Screen {
    private final MoreVillagersNetwork.ProfessionProposalPacket proposal;
    private ClientProfessionConfirmationScreen(MoreVillagersNetwork.ProfessionProposalPacket proposal) { super(Component.literal("Сменить профессию?")); this.proposal = proposal; }
    public static void open(MoreVillagersNetwork.ProfessionProposalPacket proposal) { Minecraft.getInstance().setScreen(new ClientProfessionConfirmationScreen(proposal)); }
    @Override protected void init() {
        addRenderableWidget(Button.builder(Component.literal("Подтвердить"), b -> resolve(true)).bounds(width / 2 - 105, height / 2 + 42, 100, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Отмена"), b -> resolve(false)).bounds(width / 2 + 5, height / 2 + 42, 100, 20).build());
    }
    @Override public void render(GuiGraphics g, int x, int y, float p) {
        renderBackground(g); int cx=width/2; int top=height/2-55;
        g.drawCenteredString(font, title, cx, top, 0xFFFFFF);
        g.drawCenteredString(font, "Сейчас: " + proposal.oldProfession() + ", уровень " + proposal.oldLevel(), cx, top+18, 0xE0E0E0);
        g.drawCenteredString(font, "Новая профессия: " + proposal.newProfession() + ", уровень 1", cx, top+30, 0xE0E0E0);
        g.drawCenteredString(font, "Сделки и опыт выбранного жителя будут сброшены", cx, top+42, 0xFFAAAA);
        if (proposal.workplaceOccupied()) g.drawCenteredString(font, "Рабочее место будет передано выбранному жителю", cx, top+54, 0xFFAAAA);
        super.render(g,x,y,p);
    }
    @Override public boolean shouldCloseOnEsc() { return true; }
    @Override public void onClose() { resolve(false); }
    private void resolve(boolean confirmed) { MoreVillagersNetwork.CHANNEL.sendToServer(new MoreVillagersNetwork.ResolveProfessionProposalPacket(confirmed)); Minecraft.getInstance().setScreen(null); }
}
