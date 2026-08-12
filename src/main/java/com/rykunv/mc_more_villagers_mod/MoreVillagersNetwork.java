package com.rykunv.mc_more_villagers_mod;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.Supplier;

public final class MoreVillagersNetwork {
    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            ResourceLocation.fromNamespaceAndPath(MoreVillagersMod.MOD_ID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );
    private static int nextPacketId;

    private MoreVillagersNetwork() {
    }

    public static void register() {
        CHANNEL.messageBuilder(CancelVillagerBedSelectionPacket.class, nextPacketId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(CancelVillagerBedSelectionPacket::encode)
                .decoder(CancelVillagerBedSelectionPacket::decode)
                .consumerMainThread(CancelVillagerBedSelectionPacket::handle)
                .add();
    }

    public record CancelVillagerBedSelectionPacket() {
        public static void encode(CancelVillagerBedSelectionPacket packet, FriendlyByteBuf buffer) {
        }

        public static CancelVillagerBedSelectionPacket decode(FriendlyByteBuf buffer) {
            return new CancelVillagerBedSelectionPacket();
        }

        public static void handle(CancelVillagerBedSelectionPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
            NetworkEvent.Context context = contextSupplier.get();
            context.enqueueWork(() -> {
                if (context.getSender() != null) {
                    VillagerBedAssignmentEvents.cancelSelection(context.getSender());
                }
            });
            context.setPacketHandled(true);
        }
    }
}
