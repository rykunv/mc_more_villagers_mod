package com.rykunv.mc_more_villagers_mod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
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
        update(selected, homeInCurrentDimension, home, "");
    }

    public static void update(boolean selected, boolean homeInCurrentDimension, Optional<net.minecraft.core.BlockPos> home, String villagerName) {
        update(selected, homeInCurrentDimension, home, villagerName, "");
    }

    public static void update(boolean selected, boolean homeInCurrentDimension, Optional<net.minecraft.core.BlockPos> home, String villagerName, String cropName) {
        state = selected ? Optional.of(new BedHudState(homeInCurrentDimension, home, villagerName, cropName)) : Optional.empty();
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
        Optional<BlockState> workplace = workplaceAt(mode, hudState);
        graphics.fill(8, 8, 196, 64, 0xA0101010);
        graphics.drawString(Minecraft.getInstance().font, Component.literal(villagerTitle(hudState.villagerName())), 12, 12, 0xFFFFFF, true);
        graphics.renderItem(targetIcon(mode, workplace), 11, 31);
        graphics.drawString(Minecraft.getInstance().font, Component.literal(targetText(mode, hudState, workplace)), 33, 35,
                mode == VillagerAssignmentMode.FIELD ? 0xFFFF55 : mode == VillagerAssignmentMode.PASTURE ? 0x70E070 : mode == VillagerAssignmentMode.FISHING ? 0x55DDEE : 0xE0E0E0, false);
        if (!hudState.cropName().isBlank()) graphics.drawString(Minecraft.getInstance().font,
                Component.literal(cropText(hudState.cropName())), 12, 52, 0xA0E0A0, false);
        renderDirectionArrow(graphics, hudState);
    }

    static String headerText() {
        return "Информация о жителе";
    }

    static String distanceText(int distance) {
        return distance + " м. от вас";
    }

    static String villagerTitle(String customName) {
        return customName.isBlank() ? "Житель" : customName;
    }

    static String cropText(String cropName) { return "Культура: " + (cropName.isBlank() ? "не выбрана" : cropName); }

    static String compactTargetText(VillagerAssignmentMode mode, int distance) {
        return targetLabel(mode) + " · " + distanceText(distance);
    }

    static ItemStack targetIcon(VillagerAssignmentMode mode, Optional<BlockState> workplace) {
        if (mode == VillagerAssignmentMode.BED) {
            return new ItemStack(Items.RED_BED);
        }
        if (mode == VillagerAssignmentMode.FIELD) {
            return new ItemStack(Blocks.FARMLAND);
        }
        if (mode == VillagerAssignmentMode.PASTURE) return new ItemStack(Blocks.GRASS_BLOCK);
        if (mode == VillagerAssignmentMode.FISHING) return new ItemStack(Items.FISHING_ROD);
        return workplace.filter(state -> !state.isAir())
                .map(state -> new ItemStack(state.getBlock().asItem()))
                .orElseGet(() -> new ItemStack(Items.LECTERN));
    }

    private static Optional<BlockState> workplaceAt(VillagerAssignmentMode mode, BedHudState hudState) {
        if (mode != VillagerAssignmentMode.PROFESSION || !hudState.homeInCurrentDimension() || hudState.home().isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(Minecraft.getInstance().level.getBlockState(hudState.home().orElseThrow()));
    }

    private static String targetText(VillagerAssignmentMode mode, BedHudState hudState, Optional<BlockState> workplace) {
        String targetName = mode == VillagerAssignmentMode.PROFESSION ? workplace
                .filter(state -> !state.isAir())
                .map(state -> state.getBlock().getName().getString())
                .orElse("Работа") : targetLabel(mode);
        if (hudState.home().isEmpty()) {
            return targetName + ((mode == VillagerAssignmentMode.FIELD || mode == VillagerAssignmentMode.PASTURE || mode == VillagerAssignmentMode.FISHING) ? ": не назначено" : ": не назначена");
        }
        if (!hudState.homeInCurrentDimension()) {
            return targetName + ": другое измерение";
        }
        net.minecraft.core.BlockPos home = hudState.home().orElseThrow();
        int distance = (int) Math.round(Minecraft.getInstance().player.position().distanceTo(Vec3.atCenterOf(home)));
        return targetName + " · " + distanceText(distance);
    }

    private static String targetLabel(VillagerAssignmentMode mode) {
        return switch (mode) {
            case BED -> "Кровать";
            case PROFESSION -> "Работа";
            case FIELD -> "Поле";
            case PASTURE -> "Пастбище";
            case FISHING -> "Рыбалка";
        };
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
            graphics.pose().translate(180.0F, 39.0F, 0.0F);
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

    private record BedHudState(boolean homeInCurrentDimension, Optional<net.minecraft.core.BlockPos> home, String villagerName, String cropName) {
    }
}
