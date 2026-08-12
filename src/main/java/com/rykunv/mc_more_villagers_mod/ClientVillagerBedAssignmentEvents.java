package com.rykunv.mc_more_villagers_mod;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = MoreVillagersMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ClientVillagerBedAssignmentEvents {
    private ClientVillagerBedAssignmentEvents() {
    }

    @SubscribeEvent
    public static void cancelSelectionInAir(PlayerInteractEvent.RightClickEmpty event) {
        if (event.getHand() != InteractionHand.MAIN_HAND || !(event.getEntity() instanceof LocalPlayer player)) {
            return;
        }
        if (player.isShiftKeyDown() && player.getMainHandItem().isEmpty()) {
            MoreVillagersNetwork.CHANNEL.sendToServer(new MoreVillagersNetwork.CancelVillagerBedSelectionPacket());
        }
    }
}
