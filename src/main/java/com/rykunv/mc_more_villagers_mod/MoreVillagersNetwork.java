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
import net.minecraftforge.network.NetworkHooks;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.network.chat.Component;

import java.util.function.Supplier;

public final class MoreVillagersNetwork {
    private static final String PROTOCOL_VERSION = "7";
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
        CHANNEL.messageBuilder(SetVillagerAssignmentModePacket.class, nextPacketId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(SetVillagerAssignmentModePacket::encode)
                .decoder(SetVillagerAssignmentModePacket::decode)
                .consumerMainThread(SetVillagerAssignmentModePacket::handle)
                .add();
        CHANNEL.messageBuilder(ProfessionProposalPacket.class, nextPacketId++, NetworkDirection.PLAY_TO_CLIENT).encoder(ProfessionProposalPacket::encode).decoder(ProfessionProposalPacket::decode).consumerMainThread(ProfessionProposalPacket::handle).add();
        CHANNEL.messageBuilder(ResolveProfessionProposalPacket.class, nextPacketId++, NetworkDirection.PLAY_TO_SERVER).encoder(ResolveProfessionProposalPacket::encode).decoder(ResolveProfessionProposalPacket::decode).consumerMainThread(ResolveProfessionProposalPacket::handle).add();
        CHANNEL.messageBuilder(OpenVillagerWorkInventoryPacket.class, nextPacketId++, NetworkDirection.PLAY_TO_SERVER).encoder(OpenVillagerWorkInventoryPacket::encode).decoder(OpenVillagerWorkInventoryPacket::decode).consumerMainThread(OpenVillagerWorkInventoryPacket::handle).add();
        CHANNEL.messageBuilder(ContextVillagerActionPacket.class, nextPacketId++, NetworkDirection.PLAY_TO_SERVER).encoder(ContextVillagerActionPacket::encode).decoder(ContextVillagerActionPacket::decode).consumerMainThread(ContextVillagerActionPacket::handle).add();
        CHANNEL.messageBuilder(AssignmentModeUpdatePacket.class, nextPacketId++, NetworkDirection.PLAY_TO_CLIENT).encoder(AssignmentModeUpdatePacket::encode).decoder(AssignmentModeUpdatePacket::decode).consumerMainThread(AssignmentModeUpdatePacket::handle).add();
        CHANNEL.messageBuilder(FarmerFieldOutlinePacket.class, nextPacketId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(FarmerFieldOutlinePacket::encode).decoder(FarmerFieldOutlinePacket::decode)
                .consumerMainThread(FarmerFieldOutlinePacket::handle).add();
        CHANNEL.messageBuilder(FarmerCropProposalPacket.class, nextPacketId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(FarmerCropProposalPacket::encode).decoder(FarmerCropProposalPacket::decode)
                .consumerMainThread(FarmerCropProposalPacket::handle).add();
        CHANNEL.messageBuilder(ResolveFarmerCropProposalPacket.class, nextPacketId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(ResolveFarmerCropProposalPacket::encode).decoder(ResolveFarmerCropProposalPacket::decode)
                .consumerMainThread(ResolveFarmerCropProposalPacket::handle).add();
        CHANNEL.messageBuilder(FarmerDiagnosticsPacket.class, nextPacketId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(FarmerDiagnosticsPacket::encode).decoder(FarmerDiagnosticsPacket::decode)
                .consumerMainThread(FarmerDiagnosticsPacket::handle).add();
        CHANNEL.messageBuilder(ShepherdPastureOutlinePacket.class, nextPacketId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(ShepherdPastureOutlinePacket::encode).decoder(ShepherdPastureOutlinePacket::decode)
                .consumerMainThread(ShepherdPastureOutlinePacket::handle).add();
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

    public record SetVillagerAssignmentModePacket(VillagerAssignmentMode mode) {
        public static void encode(SetVillagerAssignmentModePacket packet, FriendlyByteBuf buffer) {
            buffer.writeEnum(packet.mode);
        }

        public static SetVillagerAssignmentModePacket decode(FriendlyByteBuf buffer) {
            return new SetVillagerAssignmentModePacket(buffer.readEnum(VillagerAssignmentMode.class));
        }

        public static void handle(SetVillagerAssignmentModePacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
            NetworkEvent.Context context = contextSupplier.get();
            context.enqueueWork(() -> {
                if (context.getSender() != null) {
                    VillagerBedAssignmentEvents.setAssignmentMode(context.getSender(), packet.mode);
                }
            });
            context.setPacketHandled(true);
        }
    }

    public static void sendFeedback(net.minecraft.server.level.ServerPlayer player, BedAssignmentFeedback feedback) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new BedAssignmentFeedbackPacket(feedback));
    }

    public static void sendSelectedVillagerHud(net.minecraft.server.level.ServerPlayer player, boolean selected, boolean homeInCurrentDimension, java.util.Optional<net.minecraft.core.BlockPos> home, String villagerName, String cropName) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new SelectedVillagerHudPacket(selected, homeInCurrentDimension, home, villagerName, cropName));
    }
    public static void sendProfessionProposal(net.minecraft.server.level.ServerPlayer player, ProfessionChangeProposal proposal, net.minecraft.world.entity.npc.VillagerProfession oldProfession, int oldLevel) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new ProfessionProposalPacket(proposal.profession().name(), oldProfession.name(), oldLevel, proposal.currentOwnerId().isPresent()));
    }
    public static void sendFarmerCropProposal(net.minecraft.server.level.ServerPlayer player, McFarmerCrop crop) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new FarmerCropProposalPacket(crop.name().toLowerCase(java.util.Locale.ROOT)));
    }

    public record FarmerCropProposalPacket(String cropName) {
        public static void encode(FarmerCropProposalPacket packet, FriendlyByteBuf buffer) { buffer.writeUtf(packet.cropName); }
        public static FarmerCropProposalPacket decode(FriendlyByteBuf buffer) { return new FarmerCropProposalPacket(buffer.readUtf()); }
        public static void handle(FarmerCropProposalPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
            NetworkEvent.Context context = contextSupplier.get();
            context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientFarmerCropConfirmationScreen.open(packet)));
            context.setPacketHandled(true);
        }
    }

    public record ResolveFarmerCropProposalPacket(boolean confirmed) {
        public static void encode(ResolveFarmerCropProposalPacket packet, FriendlyByteBuf buffer) { buffer.writeBoolean(packet.confirmed); }
        public static ResolveFarmerCropProposalPacket decode(FriendlyByteBuf buffer) { return new ResolveFarmerCropProposalPacket(buffer.readBoolean()); }
        public static void handle(ResolveFarmerCropProposalPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
            NetworkEvent.Context context = contextSupplier.get();
            context.enqueueWork(() -> { if (context.getSender() != null) VillagerBedAssignmentEvents.resolveFarmerCropProposal(context.getSender(), packet.confirmed); });
            context.setPacketHandled(true);
        }
    }

    public record ProfessionProposalPacket(String newProfession, String oldProfession, int oldLevel, boolean workplaceOccupied) {
        public static void encode(ProfessionProposalPacket p, FriendlyByteBuf b) { b.writeUtf(p.newProfession); b.writeUtf(p.oldProfession); b.writeVarInt(p.oldLevel); b.writeBoolean(p.workplaceOccupied); }
        public static ProfessionProposalPacket decode(FriendlyByteBuf b) { return new ProfessionProposalPacket(b.readUtf(), b.readUtf(), b.readVarInt(), b.readBoolean()); }
        public static void handle(ProfessionProposalPacket p, Supplier<NetworkEvent.Context> c) { NetworkEvent.Context x=c.get(); x.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientProfessionConfirmationScreen.open(p))); x.setPacketHandled(true); }
    }

    public record ResolveProfessionProposalPacket(boolean confirmed) {
        public static void encode(ResolveProfessionProposalPacket p, FriendlyByteBuf b) { b.writeBoolean(p.confirmed); }
        public static ResolveProfessionProposalPacket decode(FriendlyByteBuf b) { return new ResolveProfessionProposalPacket(b.readBoolean()); }
        public static void handle(ResolveProfessionProposalPacket p, Supplier<NetworkEvent.Context> c) { NetworkEvent.Context x=c.get(); x.enqueueWork(() -> { if (x.getSender()!=null) VillagerBedAssignmentEvents.resolveProfessionProposal(x.getSender(), p.confirmed); }); x.setPacketHandled(true); }
    }

    public record OpenVillagerWorkInventoryPacket(int villagerEntityId) {
        public static void encode(OpenVillagerWorkInventoryPacket packet, FriendlyByteBuf buffer) { buffer.writeVarInt(packet.villagerEntityId); }
        public static OpenVillagerWorkInventoryPacket decode(FriendlyByteBuf buffer) { return new OpenVillagerWorkInventoryPacket(buffer.readVarInt()); }
        public static void handle(OpenVillagerWorkInventoryPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
            NetworkEvent.Context context = contextSupplier.get();
            context.enqueueWork(() -> { if (context.getSender() != null && context.getSender().serverLevel().getEntity(packet.villagerEntityId) instanceof net.minecraft.world.entity.npc.Villager villager && !villager.isBaby() && context.getSender().distanceToSqr(villager) <= 36.0D) villager.getCapability(McVillagerWorkInventoryCapability.CAPABILITY).ifPresent(inventory -> {
                boolean editable = context.getSender().getAbilities().instabuild;
                int villagerLevel = villager.getVillagerData().getLevel();
                NetworkHooks.openScreen(context.getSender(), new SimpleMenuProvider((id, playerInventory, player) -> new McVillagerWorkInventoryMenu(id, playerInventory, inventory, editable, villagerLevel,
                        slot -> McVillagerWorkReserveCalculator.forVillager(villager, inventory).reservedInSlot(slot),
                        slot -> {
                            net.minecraft.world.item.ItemStack stack = inventory.getStackInSlot(slot);
                            McTradePrice price = McTradePriceEditor.prices().get(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()));
                            return price == null ? 0 : price.bundleSize();
                        }), Component.literal("Инвентарь: ").append(villager.getDisplayName())), buffer -> {
                    buffer.writeBoolean(editable);
                    buffer.writeVarInt(villagerLevel);
                });
            }); });
            context.setPacketHandled(true);
        }
    }

    public record ContextVillagerActionPacket(Target target, int entityId, net.minecraft.core.BlockPos blockPos) {
        enum Target { ENTITY, BLOCK, EMPTY }
        static ContextVillagerActionPacket entity(int entityId) { return new ContextVillagerActionPacket(Target.ENTITY, entityId, net.minecraft.core.BlockPos.ZERO); }
        static ContextVillagerActionPacket block(net.minecraft.core.BlockPos blockPos) { return new ContextVillagerActionPacket(Target.BLOCK, -1, blockPos); }
        static ContextVillagerActionPacket empty() { return new ContextVillagerActionPacket(Target.EMPTY, -1, net.minecraft.core.BlockPos.ZERO); }
        public static void encode(ContextVillagerActionPacket packet, FriendlyByteBuf buffer) { buffer.writeEnum(packet.target); buffer.writeVarInt(packet.entityId); buffer.writeBlockPos(packet.blockPos); }
        public static ContextVillagerActionPacket decode(FriendlyByteBuf buffer) { return new ContextVillagerActionPacket(buffer.readEnum(Target.class), buffer.readVarInt(), buffer.readBlockPos()); }
        public static void handle(ContextVillagerActionPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
            NetworkEvent.Context context = contextSupplier.get();
            context.enqueueWork(() -> { if (context.getSender() != null) VillagerBedAssignmentEvents.handleContextAction(context.getSender(), packet.target, packet.entityId, packet.blockPos); });
            context.setPacketHandled(true);
        }
    }

    public record AssignmentModeUpdatePacket(VillagerAssignmentMode mode) {
        public static void encode(AssignmentModeUpdatePacket packet, FriendlyByteBuf buffer) { buffer.writeEnum(packet.mode); }
        public static AssignmentModeUpdatePacket decode(FriendlyByteBuf buffer) { return new AssignmentModeUpdatePacket(buffer.readEnum(VillagerAssignmentMode.class)); }
        public static void handle(AssignmentModeUpdatePacket packet, Supplier<NetworkEvent.Context> contextSupplier) { NetworkEvent.Context context = contextSupplier.get(); context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientVillagerAssignmentModeEvents.updateMode(packet.mode))); context.setPacketHandled(true); }
    }

    public static void sendAssignmentMode(net.minecraft.server.level.ServerPlayer player, VillagerAssignmentMode mode) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new AssignmentModeUpdatePacket(mode));
    }

    public static void sendFarmerFieldOutline(net.minecraft.server.level.ServerPlayer player, java.util.Optional<McFarmerField> field) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new FarmerFieldOutlinePacket(field));
    }
    public static void sendShepherdPastureOutline(net.minecraft.server.level.ServerPlayer player, java.util.Optional<McShepherdPasture> pasture) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new ShepherdPastureOutlinePacket(pasture));
    }

    public static void sendFarmerDiagnostics(net.minecraft.world.entity.npc.Villager villager, String message) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> villager), new FarmerDiagnosticsPacket(message));
    }

    public record FarmerDiagnosticsPacket(String message) {
        public static void encode(FarmerDiagnosticsPacket packet, FriendlyByteBuf buffer) { buffer.writeUtf(packet.message); }
        public static FarmerDiagnosticsPacket decode(FriendlyByteBuf buffer) { return new FarmerDiagnosticsPacket(buffer.readUtf()); }
        public static void handle(FarmerDiagnosticsPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
            NetworkEvent.Context context = contextSupplier.get();
            context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientDiagnostics.trace(packet.message)));
            context.setPacketHandled(true);
        }
    }

    public record FarmerFieldOutlinePacket(java.util.Optional<McFarmerField> field) {
        public static void encode(FarmerFieldOutlinePacket packet, FriendlyByteBuf buffer) {
            buffer.writeBoolean(packet.field.isPresent());
            packet.field.ifPresent(value -> {
                buffer.writeInt(value.minX()); buffer.writeInt(value.maxX());
                buffer.writeInt(value.minY()); buffer.writeInt(value.maxY());
                buffer.writeInt(value.minZ()); buffer.writeInt(value.maxZ());
            });
        }
        public static FarmerFieldOutlinePacket decode(FriendlyByteBuf buffer) {
            if (!buffer.readBoolean()) return new FarmerFieldOutlinePacket(java.util.Optional.empty());
            return new FarmerFieldOutlinePacket(java.util.Optional.of(new McFarmerField(
                    buffer.readInt(), buffer.readInt(), buffer.readInt(), buffer.readInt(), buffer.readInt(), buffer.readInt())));
        }
        public static void handle(FarmerFieldOutlinePacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
            NetworkEvent.Context context = contextSupplier.get();
            context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> ClientFarmerFieldPreview.updateAssignedField(packet.field)));
            context.setPacketHandled(true);
        }
    }

    public record ShepherdPastureOutlinePacket(java.util.Optional<McShepherdPasture> pasture) {
        public static void encode(ShepherdPastureOutlinePacket packet, FriendlyByteBuf buffer) {
            buffer.writeBoolean(packet.pasture.isPresent());
            packet.pasture.ifPresent(value -> { buffer.writeInt(value.minX()); buffer.writeInt(value.maxX()); buffer.writeInt(value.minY()); buffer.writeInt(value.maxY()); buffer.writeInt(value.minZ()); buffer.writeInt(value.maxZ()); });
        }
        public static ShepherdPastureOutlinePacket decode(FriendlyByteBuf buffer) {
            if (!buffer.readBoolean()) return new ShepherdPastureOutlinePacket(java.util.Optional.empty());
            return new ShepherdPastureOutlinePacket(java.util.Optional.of(new McShepherdPasture(buffer.readInt(), buffer.readInt(), buffer.readInt(), buffer.readInt(), buffer.readInt(), buffer.readInt())));
        }
        public static void handle(ShepherdPastureOutlinePacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
            NetworkEvent.Context context = contextSupplier.get();
            context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientShepherdPasturePreview.update(packet.pasture)));
            context.setPacketHandled(true);
        }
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

    public record SelectedVillagerHudPacket(boolean selected, boolean homeInCurrentDimension, java.util.Optional<net.minecraft.core.BlockPos> home, String villagerName, String cropName) {
        public static void encode(SelectedVillagerHudPacket packet, FriendlyByteBuf buffer) {
            buffer.writeBoolean(packet.selected);
            buffer.writeBoolean(packet.homeInCurrentDimension);
            buffer.writeBoolean(packet.home.isPresent());
            packet.home.ifPresent(buffer::writeBlockPos);
            buffer.writeUtf(packet.villagerName);
            buffer.writeUtf(packet.cropName);
        }

        public static SelectedVillagerHudPacket decode(FriendlyByteBuf buffer) {
            boolean selected = buffer.readBoolean();
            boolean homeInCurrentDimension = buffer.readBoolean();
            java.util.Optional<net.minecraft.core.BlockPos> home = buffer.readBoolean() ? java.util.Optional.of(buffer.readBlockPos()) : java.util.Optional.empty();
            return new SelectedVillagerHudPacket(selected, homeInCurrentDimension, home, buffer.readUtf(), buffer.readUtf());
        }

        public static void handle(SelectedVillagerHudPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
            NetworkEvent.Context context = contextSupplier.get();
            context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientSelectedVillagerHud.update(packet.selected, packet.homeInCurrentDimension, packet.home, packet.villagerName, packet.cropName)));
            context.setPacketHandled(true);
        }
    }
}
