package com.rykunv.mc_more_villagers_mod;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = MoreVillagersMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ClientVillagerAssignmentModeEvents {
    private static VillagerAssignmentMode mode = VillagerAssignmentMode.BED;

    private ClientVillagerAssignmentModeEvents() {
    }

    @SubscribeEvent
    public static void handleKeys(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        while (ClientVillagerAssignmentModeKey.TOGGLE_MODE.consumeClick()) {
            sendContextAction();
        }
        while (ClientVillagerAssignmentModeKey.OPEN_WORK_INVENTORY.consumeClick()) {
            if (Minecraft.getInstance().hitResult instanceof EntityHitResult hit && hit.getEntity() instanceof Villager) {
                MoreVillagersNetwork.CHANNEL.sendToServer(new MoreVillagersNetwork.OpenVillagerWorkInventoryPacket(hit.getEntity().getId()));
            }
        }
    }

    public static VillagerAssignmentMode mode() {
        return mode;
    }

    public static void updateMode(VillagerAssignmentMode updatedMode) {
        mode = updatedMode;
        ClientFarmerFieldPreview.clear();
        ClientShepherdPasturePreview.clear();
    }

    private static void sendContextAction() {
        Minecraft minecraft = Minecraft.getInstance();
        HitResult hit = McFisherSelectionRaycastPolicy.includeFluids(mode) && minecraft.player != null
                ? minecraft.player.pick(6.0D, 0.0F, true)
                : minecraft.hitResult;
        if (hit instanceof EntityHitResult entityHit && entityHit.getEntity() instanceof Villager) {
            MoreVillagersNetwork.CHANNEL.sendToServer(MoreVillagersNetwork.ContextVillagerActionPacket.entity(entityHit.getEntity().getId()));
        } else if (hit instanceof BlockHitResult blockHit && hit.getType() == HitResult.Type.BLOCK) {
            ClientFarmerFieldPreview.handleContextBlock(blockHit.getBlockPos());
            ClientShepherdPasturePreview.handleContextBlock(blockHit.getBlockPos());
            MoreVillagersNetwork.CHANNEL.sendToServer(MoreVillagersNetwork.ContextVillagerActionPacket.block(blockHit.getBlockPos()));
        } else {
            ClientFarmerFieldPreview.clear();
            ClientShepherdPasturePreview.clear();
            MoreVillagersNetwork.CHANNEL.sendToServer(MoreVillagersNetwork.ContextVillagerActionPacket.empty());
        }
    }
}
