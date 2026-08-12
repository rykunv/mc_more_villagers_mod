package com.rykunv.mc_more_villagers_mod;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;

import java.util.function.Supplier;

public final class MoreVillagersNetwork {
    private static final String PROTOCOL_VERSION = "2";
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
        CHANNEL.messageBuilder(BedAssignmentFeedbackPacket.class, nextPacketId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(BedAssignmentFeedbackPacket::encode)
                .decoder(BedAssignmentFeedbackPacket::decode)
                .consumerMainThread(BedAssignmentFeedbackPacket::handle)
                .add();
        CHANNEL.messageBuilder(SelectedVillagerHudPacket.class, nextPacketId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(SelectedVillagerHudPacket::encode)
                .decoder(SelectedVillagerHudPacket::decode)
                .consumerMainThread(SelectedVillagerHudPacket::handle)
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

    public static void sendFeedback(net.minecraft.server.level.ServerPlayer player, BedAssignmentFeedback feedback) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new BedAssignmentFeedbackPacket(feedback));
    }

    public static void sendSelectedVillagerHud(net.minecraft.server.level.ServerPlayer player, boolean selected, boolean homeInCurrentDimension, java.util.Optional<net.minecraft.core.BlockPos> home) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new SelectedVillagerHudPacket(selected, homeInCurrentDimension, home));
    }

    public record BedAssignmentFeedbackPacket(BedAssignmentFeedback feedback) {
        public static void encode(BedAssignmentFeedbackPacket packet, FriendlyByteBuf buffer) {
            buffer.writeUtf(packet.feedback.hotbarMessage());
            buffer.writeUtf(packet.feedback.detailedMessage());
            buffer.writeBoolean(packet.feedback.isError());
        }

        public static BedAssignmentFeedbackPacket decode(FriendlyByteBuf buffer) {
            return new BedAssignmentFeedbackPacket(new BedAssignmentFeedback(buffer.readUtf(), buffer.readUtf(), buffer.readBoolean()));
        }

        public static void handle(BedAssignmentFeedbackPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
            NetworkEvent.Context context = contextSupplier.get();
            context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientDiagnostics.show(packet.feedback)));
            context.setPacketHandled(true);
        }
    }

    public record SelectedVillagerHudPacket(boolean selected, boolean homeInCurrentDimension, java.util.Optional<net.minecraft.core.BlockPos> home) {
        public static void encode(SelectedVillagerHudPacket packet, FriendlyByteBuf buffer) {
            buffer.writeBoolean(packet.selected);
            buffer.writeBoolean(packet.homeInCurrentDimension);
            buffer.writeBoolean(packet.home.isPresent());
            packet.home.ifPresent(buffer::writeBlockPos);
        }

        public static SelectedVillagerHudPacket decode(FriendlyByteBuf buffer) {
            boolean selected = buffer.readBoolean();
            boolean homeInCurrentDimension = buffer.readBoolean();
            java.util.Optional<net.minecraft.core.BlockPos> home = buffer.readBoolean() ? java.util.Optional.of(buffer.readBlockPos()) : java.util.Optional.empty();
            return new SelectedVillagerHudPacket(selected, homeInCurrentDimension, home);
        }

        public static void handle(SelectedVillagerHudPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
            NetworkEvent.Context context = contextSupplier.get();
            context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientSelectedVillagerHud.update(packet.selected, packet.homeInCurrentDimension, packet.home)));
            context.setPacketHandled(true);
        }
    }
}
