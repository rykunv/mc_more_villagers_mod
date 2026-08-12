package com.rykunv.mc_more_villagers_mod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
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
        graphics.fill(8, 8, 236, 42, 0xA0101010);
        graphics.renderItem(new ItemStack(Items.RED_BED), 12, 17);
        graphics.drawString(Minecraft.getInstance().font, Component.literal("Житель выбран"), 34, 12, 0xFFFFFF, true);
        graphics.drawString(Minecraft.getInstance().font, Component.literal(bedText(hudState)), 34, 27, 0xE0E0E0, false);
    }

    private static String bedText(BedHudState hudState) {
        if (hudState.home().isEmpty()) {
            return "Кровать: не назначена";
        }
        if (!hudState.homeInCurrentDimension()) {
            return "Кровать: другое измерение";
        }
        net.minecraft.core.BlockPos home = hudState.home().orElseThrow();
        int distance = (int) Math.round(Minecraft.getInstance().player.position().distanceTo(Vec3.atCenterOf(home)));
        return "Кровать: " + home.getX() + ", " + home.getY() + ", " + home.getZ() + " (" + distance + " м.)";
    }

    private record BedHudState(boolean homeInCurrentDimension, Optional<net.minecraft.core.BlockPos> home) {
    }
}
