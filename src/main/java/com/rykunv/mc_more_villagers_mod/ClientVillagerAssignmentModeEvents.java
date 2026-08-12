package com.rykunv.mc_more_villagers_mod;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = MoreVillagersMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ClientVillagerAssignmentModeEvents {
    private static VillagerAssignmentMode mode = VillagerAssignmentMode.BED;

    private ClientVillagerAssignmentModeEvents() {
    }

    @SubscribeEvent
    public static void toggleMode(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        while (ClientVillagerAssignmentModeKey.TOGGLE_MODE.consumeClick()) {
            mode = mode.next();
            MoreVillagersNetwork.CHANNEL.sendToServer(new MoreVillagersNetwork.SetVillagerAssignmentModePacket(mode));
        }
    }

    public static VillagerAssignmentMode mode() {
        return mode;
    }
}
