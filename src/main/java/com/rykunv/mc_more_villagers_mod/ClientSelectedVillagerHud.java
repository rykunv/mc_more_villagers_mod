package com.rykunv.mc_more_villagers_mod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import com.mojang.math.Axis;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Optional;

@Mod.EventBusSubscriber(modid = MoreVillagersMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ClientSelectedVillagerHud {
    private static Optional<BedHudState> state = Optional.empty();

    private ClientSelectedVillagerHud() {
    }

    public static void update(boolean selected, boolean homeInCurrentDimension, Optional<net.minecraft.core.BlockPos> home) {
        state = selected ? Optional.of(new BedHudState(homeInCurrentDimension, home)) : Optional.empty();
    }

    static Optional<net.minecraft.core.BlockPos> selectedBedForDirection() {
        return state.filter(BedHudState::homeInCurrentDimension).flatMap(BedHudState::home);
    }

    @SubscribeEvent
    public static void clearOnLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        state = Optional.empty();
    }

    @SubscribeEvent
    public static void render(RenderGuiEvent.Post event) {
        if (state.isEmpty() || Minecraft.getInstance().player == null) {
            return;
        }
        GuiGraphics graphics = event.getGuiGraphics();
        BedHudState hudState = state.orElseThrow();
        VillagerAssignmentMode mode = ClientVillagerAssignmentModeEvents.mode();
        graphics.fill(8, 8, 196, 38, 0xA0101010);
        graphics.renderItem(new ItemStack(mode == VillagerAssignmentMode.BED ? Items.RED_BED : Items.LECTERN), 11, 15);
        graphics.drawString(Minecraft.getInstance().font, Component.literal(targetText(mode, hudState)), 33, 19, 0xE0E0E0, false);
        renderDirectionArrow(graphics, hudState);
    }

    static String headerText() {
        return "Информация о жителе";
    }

    static String distanceText(int distance) {
        return distance + " м. от вас";
    }

    static String compactTargetText(VillagerAssignmentMode mode, int distance) {
        return (mode == VillagerAssignmentMode.BED ? "Кровать" : "Работа") + " · " + distanceText(distance);
    }

    private static String targetText(VillagerAssignmentMode mode, BedHudState hudState) {
        String targetName = mode == VillagerAssignmentMode.BED ? "Кровать" : "Работа";
        if (hudState.home().isEmpty()) {
            return targetName + ": не назначена";
        }
        if (!hudState.homeInCurrentDimension()) {
            return targetName + ": другое измерение";
        }
        net.minecraft.core.BlockPos home = hudState.home().orElseThrow();
        int distance = (int) Math.round(Minecraft.getInstance().player.position().distanceTo(Vec3.atCenterOf(home)));
        return compactTargetText(mode, distance);
    }

    private static void renderDirectionArrow(GuiGraphics graphics, BedHudState hudState) {
        Optional<net.minecraft.core.BlockPos> bed = selectedBedForDirection();
        if (bed.isEmpty()) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        float rotation = BedHudDirection.rotationDegrees(
                minecraft.player.position(),
                minecraft.player.getYRot(),
                bed.orElseThrow()
        );
        graphics.pose().pushPose();
        try {
            graphics.pose().translate(180.0F, 23.0F, 0.0F);
            graphics.pose().mulPose(Axis.ZP.rotationDegrees(rotation));
            drawArrow(graphics);
        } finally {
            graphics.pose().popPose();
        }
    }

    private static void drawArrow(GuiGraphics graphics) {
        int color = 0xFFFFFFFF;
        graphics.fill(-1, -8, 2, -5, color);
        graphics.fill(-3, -5, 4, -2, color);
        graphics.fill(-5, -2, 6, 1, color);
        graphics.fill(-2, 1, 3, 8, color);
    }

    private record BedHudState(boolean homeInCurrentDimension, Optional<net.minecraft.core.BlockPos> home) {
    }
}
