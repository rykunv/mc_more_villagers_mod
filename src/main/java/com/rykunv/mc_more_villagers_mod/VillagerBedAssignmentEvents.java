package com.rykunv.mc_more_villagers_mod;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.ChatFormatting;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = MoreVillagersMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class VillagerBedAssignmentEvents {
    private static final Map<UUID, SelectedVillager> SELECTED_VILLAGERS = new HashMap<>();
    private static final Map<UUID, GlowState> GLOWING_VILLAGERS = new HashMap<>();
    private static final VillagerAssignmentModeStore ASSIGNMENT_MODES = new VillagerAssignmentModeStore();
    private static final Map<UUID, ProfessionChangeProposal> PROFESSION_PROPOSALS = new HashMap<>();
    private static final Map<UUID, FarmerCropChangeProposal> FARMER_CROP_PROPOSALS = new HashMap<>();
    private static final Map<UUID, BlockPos> FIELD_FIRST_CORNERS = new HashMap<>();
    private static final Map<UUID, BlockPos> PASTURE_FIRST_CORNERS = new HashMap<>();

    private VillagerBedAssignmentEvents() {
    }

    public static void selectVillager(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getEntity() instanceof ServerPlayer player)
                || event.getHand() != InteractionHand.MAIN_HAND
                || !isSneakingWithEmptyMainHand(player)
                || !(event.getTarget() instanceof Villager villager)) {
            return;
        }

        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        long gameTime = player.serverLevel().getGameTime();
        Optional<UUID> selectedVillager = selectedVillager(player, gameTime);
        if (selectedVillager.filter(villager.getUUID()::equals).isPresent()) {
            clearSelection(player.server, player.getUUID());
            clearSelectedVillagerHud(player);
            sendFeedback(player, BedAssignmentFeedback.cancelled());
            return;
        }

        clearSelection(player.server, player.getUUID());
        SELECTED_VILLAGERS.put(player.getUUID(), new SelectedVillager(
                VillagerBedSelection.select(Optional.empty(), villager.getUUID(), gameTime).orElseThrow(),
                villager.level().dimension()
        ));
        addGlow(player, villager);
        showSelectedVillagerHud(player, villager);
        sendFeedback(player, BedAssignmentFeedback.selected());
    }

    public static void assignBed(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player)
                || event.getHand() != InteractionHand.MAIN_HAND
                || !isSneakingWithEmptyMainHand(player)) {
            return;
        }
        if (ASSIGNMENT_MODES.modeFor(player.getUUID()) != VillagerAssignmentMode.BED) {
            return;
        }

        Optional<UUID> selectedVillager = selectedVillager(player, player.serverLevel().getGameTime());
        if (selectedVillager.isEmpty()) {
            return;
        }

        BlockPos bedPos = resolveBedPoiPosition(player.serverLevel(), event.getPos());
        if (bedPos == null) {
            sendFeedback(player, BedAssignmentFeedback.notABed());
            return;
        }

        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        Entity entity = player.serverLevel().getEntity(selectedVillager.get());
        if (!(entity instanceof Villager villager) || !canChangeHome(villager)) {
            clearSelection(player.server, player.getUUID());
            clearSelectedVillagerHud(player);
            sendFeedback(player, BedAssignmentFeedback.villagerUnavailable());
            return;
        }

        boolean releasingHome = VillagerHomeAssignment.isCurrentHome(villager.getBrain().getMemory(MemoryModuleType.HOME), player.serverLevel().dimension(), bedPos);
        if (releasingHome) {
            sendFeedback(player, BedAssignmentFeedback.alreadyAssigned("Кровать"));
            return;
        }
        Optional<Villager> currentOwner = findCurrentOwner(player.serverLevel(), villager, bedPos);
        if (currentOwner.isPresent() && !canChangeHome(currentOwner.orElseThrow())) {
            clearSelection(player.server, player.getUUID());
            clearSelectedVillagerHud(player);
            sendFeedback(player, BedAssignmentFeedback.currentOwnerUnavailable());
            return;
        }
        Optional<net.minecraft.core.GlobalPos> currentOwnerHome = currentOwner.flatMap(owner -> owner.getBrain().getMemory(MemoryModuleType.HOME));
        currentOwner.ifPresent(owner -> VillagerHomeAssignment.releaseHome(player.serverLevel(), owner));
        boolean changed = VillagerHomeAssignment.assignOrRelease(player.serverLevel(), villager, bedPos);
        if (!changed && currentOwner.isPresent() && currentOwnerHome.isPresent()) {
            VillagerHomeAssignment.restoreHome(player.serverLevel(), currentOwner.orElseThrow(), currentOwnerHome.orElseThrow());
        }
        clearSelection(player.server, player.getUUID());
        clearSelectedVillagerHud(player);
        if (!changed) {
            sendFeedback(player, BedAssignmentFeedback.bedUnavailable(bedPos));
        } else if (releasingHome) {
            sendFeedback(player, BedAssignmentFeedback.released(bedPos));
        } else {
            sendFeedback(player, BedAssignmentFeedback.assigned(bedPos));
        }
    }

    public static void proposeProfession(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getHand() != InteractionHand.MAIN_HAND
                || !isSneakingWithEmptyMainHand(player) || ASSIGNMENT_MODES.modeFor(player.getUUID()) != VillagerAssignmentMode.PROFESSION) {
            return;
        }
        Optional<UUID> selected = selectedVillager(player, player.serverLevel().getGameTime());
        Optional<net.minecraft.world.entity.npc.VillagerProfession> profession = VillagerProfessionAssignment.professionAt(player.serverLevel(), event.getPos());
        if (selected.isEmpty() || profession.isEmpty()) {
            return;
        }
        Entity entity = player.serverLevel().getEntity(selected.orElseThrow());
        if (!(entity instanceof Villager villager) || !canChangeHome(villager)) {
            return;
        }
        if (VillagerProfessionAssignment.isCurrentJob(villager, player.serverLevel(), event.getPos(), profession.orElseThrow())) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
            sendFeedback(player, BedAssignmentFeedback.alreadyAssigned("Рабочее место"));
            return;
        }
        Optional<UUID> owner = findJobOwner(player.serverLevel(), villager, event.getPos()).map(Entity::getUUID);
        ProfessionChangeProposal proposal = new ProfessionChangeProposal(villager.getUUID(), event.getPos(), profession.orElseThrow(), owner,
                player.serverLevel().getGameTime() + 200L);
        PROFESSION_PROPOSALS.put(player.getUUID(), proposal);
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        MoreVillagersNetwork.sendProfessionProposal(player, proposal, villager.getVillagerData().getProfession(), villager.getVillagerData().getLevel());
    }

    public static void assignFarmerField(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getHand() != InteractionHand.MAIN_HAND
                || !isSneakingWithEmptyMainHand(player) || ASSIGNMENT_MODES.modeFor(player.getUUID()) != VillagerAssignmentMode.FIELD) return;
        Optional<Villager> selected = selectedVillagerFor(player);
        if (selected.isEmpty()) return;
        Villager villager = selected.orElseThrow();
        if (villager.getVillagerData().getProfession() != VillagerProfession.FARMER) {
            sendFeedback(player, BedAssignmentFeedback.fieldOnlyForFarmer());
            return;
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        BlockPos first = FIELD_FIRST_CORNERS.putIfAbsent(player.getUUID(), event.getPos());
        if (first == null) {
            sendFeedback(player, BedAssignmentFeedback.fieldFirstCorner());
            return;
        }
        McFarmerField field = McFarmerField.between(first, event.getPos());
        FIELD_FIRST_CORNERS.remove(player.getUUID());
        if (!field.fitsMaximumSize()) {
            sendFeedback(player, BedAssignmentFeedback.fieldTooLarge());
            return;
        }
        villager.getCapability(McVillagerWorkInventoryCapability.CAPABILITY).ifPresent(inventory -> inventory.setFarmerField(field));
        sendFeedback(player, BedAssignmentFeedback.fieldAssigned(field));
    }

    public static void resolveProfessionProposal(ServerPlayer player, boolean confirmed) {
        ProfessionChangeProposal proposal = PROFESSION_PROPOSALS.remove(player.getUUID());
        if (!confirmed || proposal == null || !proposal.isActive(player.serverLevel().getGameTime())) return;
        Entity target = player.serverLevel().getEntity(proposal.villagerId());
        if (!(target instanceof Villager villager) || !canChangeHome(villager)) return;
        Optional<Villager> owner = proposal.currentOwnerId().map(player.serverLevel()::getEntity).filter(Villager.class::isInstance).map(Villager.class::cast);
        Optional<net.minecraft.core.GlobalPos> ownerJob = owner.flatMap(v -> v.getBrain().getMemory(MemoryModuleType.JOB_SITE));
        owner.ifPresent(v -> v.releasePoi(MemoryModuleType.JOB_SITE));
        boolean assigned = VillagerProfessionAssignment.assign(player.serverLevel(), villager, proposal.workplace(), proposal.profession());
        if (!assigned && owner.isPresent() && ownerJob.isPresent()) VillagerProfessionAssignment.restoreJob(player.serverLevel(), owner.orElseThrow(), ownerJob.orElseThrow());
        clearSelection(player.server, player.getUUID());
        clearSelectedVillagerHud(player);
    }

    public static void resolveFarmerCropProposal(ServerPlayer player, boolean confirmed) {
        FarmerCropChangeProposal proposal = FARMER_CROP_PROPOSALS.remove(player.getUUID());
        if (!confirmed || proposal == null || !proposal.isActive(player.serverLevel().getGameTime())) return;
        Entity target = player.serverLevel().getEntity(proposal.villagerId());
        if (!(target instanceof Villager villager) || villager.isBaby()
                || villager.getVillagerData().getProfession() != VillagerProfession.FARMER
                || player.distanceToSqr(villager) > 36.0D) return;
        villager.getCapability(McVillagerWorkInventoryCapability.CAPABILITY).ifPresent(inventory -> {
            inventory.setFarmerCrop(proposal.crop());
            sendFeedback(player, BedAssignmentFeedback.cropAssigned(proposal.crop()));
        });
        if (selectedVillager(player, player.serverLevel().getGameTime()).filter(villager.getUUID()::equals).isPresent()) showSelectedVillagerHud(player, villager);
    }

    public static void cancelSelection(ServerPlayer player) {
        FIELD_FIRST_CORNERS.remove(player.getUUID());
        if (clearSelection(player.server, player.getUUID())) {
            clearSelectedVillagerHud(player);
            sendFeedback(player, BedAssignmentFeedback.cancelled());
        }
    }

    public static void setAssignmentMode(ServerPlayer player, VillagerAssignmentMode mode) {
        ASSIGNMENT_MODES.setMode(player.getUUID(), mode);
        PROFESSION_PROPOSALS.remove(player.getUUID());
        FARMER_CROP_PROPOSALS.remove(player.getUUID());
        FIELD_FIRST_CORNERS.remove(player.getUUID());
        SelectedVillager selected = SELECTED_VILLAGERS.get(player.getUUID());
        if (selected == null) {
            return;
        }
        Entity entity = player.serverLevel().getEntity(selected.selection().villagerId());
        if (entity instanceof Villager villager) {
            updateGlowForMode(player, villager, mode);
            showSelectedVillagerHud(player, villager);
        }
    }

    public static void handleContextAction(ServerPlayer player, MoreVillagersNetwork.ContextVillagerActionPacket.Target target, int entityId, BlockPos blockPos) {
        switch (target) {
            case ENTITY -> handleVillagerContext(player, entityId);
            case BLOCK -> handleBlockContext(player, blockPos);
            case EMPTY -> cancelSelection(player);
        }
    }

    private static void handleVillagerContext(ServerPlayer player, int entityId) {
        Entity entity = player.serverLevel().getEntity(entityId);
        if (!(entity instanceof Villager villager) || villager.isBaby() || player.distanceToSqr(villager) > 36.0D) return;
        Optional<McFarmerCrop> requestedCrop = McFarmerCrop.fromSeed(player.getMainHandItem().getItem());
        if (requestedCrop.isPresent() && villager.getVillagerData().getProfession() == VillagerProfession.FARMER) {
            villager.getCapability(McVillagerWorkInventoryCapability.CAPABILITY).ifPresent(inventory -> {
                McFarmerCrop requested = requestedCrop.orElseThrow();
                McFarmerCrop current = inventory.farmerCrop().orElse(null);
                if (current == requested) sendFeedback(player, BedAssignmentFeedback.alreadyAssigned("Культура"));
                else if (McFarmerCropChangePolicy.requiresConfirmation(current == null ? null : McFarmerCropChoice.Kind.valueOf(current.name()), McFarmerCropChoice.Kind.valueOf(requested.name()))) {
                    FARMER_CROP_PROPOSALS.put(player.getUUID(), new FarmerCropChangeProposal(villager.getUUID(), requested, player.serverLevel().getGameTime() + 200L));
                    MoreVillagersNetwork.sendFarmerCropProposal(player, requested);
                } else { inventory.setFarmerCrop(requested); sendFeedback(player, BedAssignmentFeedback.cropAssigned(requested)); }
            });
            if (selectedVillager(player, player.serverLevel().getGameTime()).filter(villager.getUUID()::equals).isPresent()) showSelectedVillagerHud(player, villager);
            return;
        }
        Optional<UUID> selected = selectedVillager(player, player.serverLevel().getGameTime());
        if (selected.filter(villager.getUUID()::equals).isPresent()) {
            VillagerAssignmentMode next = ASSIGNMENT_MODES.modeFor(player.getUUID())
                    .nextFor(villager.getVillagerData().getProfession() == VillagerProfession.FARMER,
                            villager.getVillagerData().getProfession() == VillagerProfession.SHEPHERD,
                            villager.getVillagerData().getProfession() == VillagerProfession.FISHERMAN);
            setAssignmentMode(player, next);
            MoreVillagersNetwork.sendAssignmentMode(player, next);
            return;
        }
        clearSelection(player.server, player.getUUID());
        FIELD_FIRST_CORNERS.remove(player.getUUID());
        ASSIGNMENT_MODES.setMode(player.getUUID(), VillagerAssignmentMode.BED);
        SELECTED_VILLAGERS.put(player.getUUID(), new SelectedVillager(
                VillagerBedSelection.select(Optional.empty(), villager.getUUID(), player.serverLevel().getGameTime()).orElseThrow(),
                villager.level().dimension()));
        addGlow(player, villager);
        showSelectedVillagerHud(player, villager);
        MoreVillagersNetwork.sendAssignmentMode(player, VillagerAssignmentMode.BED);
        sendFeedback(player, BedAssignmentFeedback.selected());
    }

    private static void handleBlockContext(ServerPlayer player, BlockPos blockPos) {
        if (player.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(blockPos)) > 36.0D || selectedVillager(player, player.serverLevel().getGameTime()).isEmpty()) return;
        switch (ASSIGNMENT_MODES.modeFor(player.getUUID())) {
            case BED -> assignBedAt(player, blockPos);
            case PROFESSION -> proposeProfessionAt(player, blockPos);
            case FIELD -> assignFarmerFieldAt(player, blockPos);
            case PASTURE -> assignShepherdPastureAt(player, blockPos);
            case FISHING -> assignFisherFishingSpotAt(player, blockPos);
        }
    }

    private static void assignBedAt(ServerPlayer player, BlockPos clickedPos) {
        BlockPos bedPos = resolveBedPoiPosition(player.serverLevel(), clickedPos);
        if (bedPos == null) { sendFeedback(player, BedAssignmentFeedback.notABed()); return; }
        Villager villager = selectedVillagerFor(player).orElse(null);
        if (villager == null || !canChangeHome(villager)) { cancelSelection(player); sendFeedback(player, BedAssignmentFeedback.villagerUnavailable()); return; }
        if (VillagerHomeAssignment.isCurrentHome(villager.getBrain().getMemory(MemoryModuleType.HOME), player.serverLevel().dimension(), bedPos)) { sendFeedback(player, BedAssignmentFeedback.alreadyAssigned("Кровать")); return; }
        Optional<Villager> currentOwner = findCurrentOwner(player.serverLevel(), villager, bedPos);
        if (currentOwner.isPresent() && !canChangeHome(currentOwner.orElseThrow())) { cancelSelection(player); sendFeedback(player, BedAssignmentFeedback.currentOwnerUnavailable()); return; }
        Optional<net.minecraft.core.GlobalPos> previous = currentOwner.flatMap(owner -> owner.getBrain().getMemory(MemoryModuleType.HOME));
        currentOwner.ifPresent(owner -> VillagerHomeAssignment.releaseHome(player.serverLevel(), owner));
        boolean changed = VillagerHomeAssignment.assignOrRelease(player.serverLevel(), villager, bedPos);
        if (!changed && currentOwner.isPresent() && previous.isPresent()) VillagerHomeAssignment.restoreHome(player.serverLevel(), currentOwner.orElseThrow(), previous.orElseThrow());
        if (changed) sendFeedback(player, BedAssignmentFeedback.assigned(bedPos)); else sendFeedback(player, BedAssignmentFeedback.bedUnavailable(bedPos));
    }

    private static void proposeProfessionAt(ServerPlayer player, BlockPos pos) {
        Optional<net.minecraft.world.entity.npc.VillagerProfession> profession = VillagerProfessionAssignment.professionAt(player.serverLevel(), pos);
        Villager villager = selectedVillagerFor(player).orElse(null);
        if (villager == null || profession.isEmpty() || !canChangeHome(villager)) return;
        if (VillagerProfessionAssignment.isCurrentJob(villager, player.serverLevel(), pos, profession.orElseThrow())) { sendFeedback(player, BedAssignmentFeedback.alreadyAssigned("Рабочее место")); return; }
        Optional<UUID> owner = findJobOwner(player.serverLevel(), villager, pos).map(Entity::getUUID);
        ProfessionChangeProposal proposal = new ProfessionChangeProposal(villager.getUUID(), pos, profession.orElseThrow(), owner, player.serverLevel().getGameTime() + 200L);
        PROFESSION_PROPOSALS.put(player.getUUID(), proposal);
        MoreVillagersNetwork.sendProfessionProposal(player, proposal, villager.getVillagerData().getProfession(), villager.getVillagerData().getLevel());
    }

    private static void assignFarmerFieldAt(ServerPlayer player, BlockPos pos) {
        Villager villager = selectedVillagerFor(player).orElse(null);
        if (villager == null) return;
        if (villager.getVillagerData().getProfession() != VillagerProfession.FARMER) { sendFeedback(player, BedAssignmentFeedback.fieldOnlyForFarmer()); return; }
        BlockPos first = FIELD_FIRST_CORNERS.putIfAbsent(player.getUUID(), pos);
        if (first == null) { sendFeedback(player, BedAssignmentFeedback.fieldFirstCorner()); return; }
        McFarmerField field = McFarmerField.between(first, pos);
        FIELD_FIRST_CORNERS.remove(player.getUUID());
        if (!field.fitsMaximumSize()) { sendFeedback(player, BedAssignmentFeedback.fieldTooLarge()); return; }
        villager.getCapability(McVillagerWorkInventoryCapability.CAPABILITY).ifPresent(inventory -> inventory.setFarmerField(field));
        MoreVillagersNetwork.sendFarmerFieldOutline(player, Optional.of(field));
        sendFeedback(player, BedAssignmentFeedback.fieldAssigned(field));
    }

    private static void assignShepherdPastureAt(ServerPlayer player, BlockPos pos) {
        Villager villager = selectedVillagerFor(player).orElse(null);
        if (villager == null) return;
        if (villager.getVillagerData().getProfession() != VillagerProfession.SHEPHERD) { sendFeedback(player, BedAssignmentFeedback.pastureOnlyForShepherd()); return; }
        BlockPos first = PASTURE_FIRST_CORNERS.putIfAbsent(player.getUUID(), pos);
        if (first == null) { sendFeedback(player, BedAssignmentFeedback.pastureFirstCorner()); return; }
        McShepherdPasture pasture = McShepherdPasture.between(first, pos);
        PASTURE_FIRST_CORNERS.remove(player.getUUID());
        if (!pasture.fitsMaximumSize()) { sendFeedback(player, BedAssignmentFeedback.pastureTooLarge()); return; }
        villager.getCapability(McVillagerWorkInventoryCapability.CAPABILITY).ifPresent(inventory -> inventory.setShepherdPasture(pasture));
        showSelectedVillagerHud(player, villager);
        sendFeedback(player, BedAssignmentFeedback.pastureAssigned(pasture));
    }

    private static void assignFisherFishingSpotAt(ServerPlayer player, BlockPos pos) {
        Villager villager = selectedVillagerFor(player).orElse(null);
        if (villager == null) return;
        if (villager.getVillagerData().getProfession() != VillagerProfession.FISHERMAN) { sendFeedback(player, BedAssignmentFeedback.fishingOnlyForFisherman()); return; }
        if (!McFisherOpenWaterValidator.isOpenWater(player.serverLevel(), pos)) {
            McFarmerDiagnostics.trace(villager, "рыбак: отклонено назначение воды " + pos + "; нужен блок-источник и два свободных блока над ним");
            sendFeedback(player, BedAssignmentFeedback.fishingNeedsOpenWater());
            return;
        }
        villager.getCapability(McVillagerWorkInventoryCapability.CAPABILITY).ifPresent(inventory -> inventory.setFisherFishingSpot(new McFisherFishingSpot(player.serverLevel().dimension(), pos)));
        McFarmerDiagnostics.trace(villager, "рыбак: назначена вода " + pos);
        showSelectedVillagerHud(player, villager);
        sendFeedback(player, BedAssignmentFeedback.fishingAssigned(pos));
    }

    @SubscribeEvent
    public static void clearExpiredSelections(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        MinecraftServer server = event.getServer();
        SELECTED_VILLAGERS.entrySet().removeIf(entry -> {
            SelectedVillager selected = entry.getValue();
            ServerLevel level = server.getLevel(selected.dimension());
            boolean expired = level == null || VillagerBedSelection.activeVillager(Optional.of(selected.selection()), level.getGameTime()).isEmpty();
            if (expired) {
                removeGlow(server, selected.selection().villagerId());
                ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
                if (player != null) {
                    clearSelectedVillagerHud(player);
                    sendFeedback(player, BedAssignmentFeedback.cancelled());
                }
            }
            return expired;
        });
    }

    @SubscribeEvent
    public static void clearSelectionOnLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            clearSelection(player.server, player.getUUID());
            ASSIGNMENT_MODES.remove(player.getUUID());
            FARMER_CROP_PROPOSALS.remove(player.getUUID());
            clearSelectedVillagerHud(player);
        }
    }

    @SubscribeEvent
    public static void clearSelectionOnDimensionChange(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            clearSelection(player.server, player.getUUID());
            clearSelectedVillagerHud(player);
        }
    }

    @SubscribeEvent
    public static void clearSelectionWhenVillagerLeaves(EntityLeaveLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof Villager villager)) {
            return;
        }

        MinecraftServer server = ((ServerLevel) event.getLevel()).getServer();
        GlowState glow = GLOWING_VILLAGERS.remove(villager.getUUID());
        if (glow != null) {
            villager.setGlowingTag(glow.wasGlowing());
        }
        SELECTED_VILLAGERS.entrySet().removeIf(entry -> {
            boolean selectedVillagerLeft = entry.getValue().selection().villagerId().equals(villager.getUUID());
            if (selectedVillagerLeft) {
                ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
                if (player != null) {
                    clearSelectedVillagerHud(player);
                }
            }
            return selectedVillagerLeft;
        });
    }

    @SubscribeEvent
    public static void clearSelectionsOnServerStopping(ServerStoppingEvent event) {
        MinecraftServer server = event.getServer();
        SELECTED_VILLAGERS.values().forEach(selected -> removeGlow(server, selected.selection().villagerId()));
        SELECTED_VILLAGERS.clear();
        GLOWING_VILLAGERS.clear();
    }

    private static boolean isSneakingWithEmptyMainHand(Player player) {
        return player.isShiftKeyDown() && player.getMainHandItem().isEmpty();
    }

    private static Optional<UUID> selectedVillager(ServerPlayer player, long gameTime) {
        SelectedVillager selected = SELECTED_VILLAGERS.get(player.getUUID());
        if (selected == null) {
            return Optional.empty();
        }
        if (!selected.dimension().equals(player.level().dimension())) {
            clearSelection(player.server, player.getUUID());
            return Optional.empty();
        }
        return VillagerBedSelection.activeVillager(Optional.of(selected.selection()), gameTime);
    }

    public static Optional<Villager> selectedVillagerFor(ServerPlayer player) {
        return selectedVillager(player, player.serverLevel().getGameTime())
                .map(player.serverLevel()::getEntity).filter(Villager.class::isInstance).map(Villager.class::cast);
    }

    private static BlockPos resolveBedPoiPosition(ServerLevel level, BlockPos clickedPos) {
        BlockState state = level.getBlockState(clickedPos);
        if (!(state.getBlock() instanceof BedBlock)) {
            return null;
        }
        if (state.getValue(BedBlock.PART) == BedPart.FOOT) {
            return clickedPos.relative(state.getValue(BedBlock.FACING));
        }
        return clickedPos;
    }

    private static boolean canChangeHome(Villager villager) {
        Brain<Villager> brain = villager.getBrain();
        return !villager.isSleeping()
                && !brain.isActive(Activity.PANIC)
                && !brain.isActive(Activity.RAID)
                && !brain.isActive(Activity.HIDE);
    }

    private static boolean clearSelection(MinecraftServer server, UUID playerId) {
        SelectedVillager selected = SELECTED_VILLAGERS.remove(playerId);
        if (selected != null) {
            removeGlow(server, selected.selection().villagerId());
            return true;
        }
        return false;
    }

    private static void sendFeedback(ServerPlayer player, BedAssignmentFeedback feedback) {
        MoreVillagersNetwork.sendFeedback(player, feedback);
    }

    private static void showSelectedVillagerHud(ServerPlayer player, Villager villager) {
        VillagerAssignmentMode mode = ASSIGNMENT_MODES.modeFor(player.getUUID());
        if (mode == VillagerAssignmentMode.FIELD) {
            Optional<McFarmerField> fieldBounds = villager.getCapability(McVillagerWorkInventoryCapability.CAPABILITY).resolve()
                    .flatMap(McVillagerWorkInventory::farmerField);
            Optional<BlockPos> fieldCenter = fieldBounds
                    .map(bounds -> new BlockPos((bounds.minX() + bounds.maxX()) / 2, villager.getBlockY(),
                            (bounds.minZ() + bounds.maxZ()) / 2));
            MoreVillagersNetwork.sendFarmerFieldOutline(player, fieldBounds);
            MoreVillagersNetwork.sendSelectedVillagerHud(player, true, true, fieldCenter, villagerTitle(villager), farmerCropName(villager));
            return;
        }
        if (mode == VillagerAssignmentMode.PASTURE) {
            Optional<McShepherdPasture> pasture = villager.getCapability(McVillagerWorkInventoryCapability.CAPABILITY).resolve().flatMap(McVillagerWorkInventory::shepherdPasture);
            Optional<BlockPos> center = pasture.map(bounds -> new BlockPos((bounds.minX() + bounds.maxX()) / 2, (bounds.minY() + bounds.maxY()) / 2, (bounds.minZ() + bounds.maxZ()) / 2));
            MoreVillagersNetwork.sendFarmerFieldOutline(player, Optional.empty());
            MoreVillagersNetwork.sendShepherdPastureOutline(player, pasture);
            MoreVillagersNetwork.sendSelectedVillagerHud(player, true, true, center, villagerTitle(villager), "");
            return;
        }
        if (mode == VillagerAssignmentMode.FISHING) {
            Optional<McFisherFishingSpot> spot = villager.getCapability(McVillagerWorkInventoryCapability.CAPABILITY).resolve().flatMap(McVillagerWorkInventory::fisherFishingSpot);
            Optional<BlockPos> water = spot.filter(value -> value.isIn(player.serverLevel().dimension())).map(McFisherFishingSpot::water);
            MoreVillagersNetwork.sendFarmerFieldOutline(player, Optional.empty());
            MoreVillagersNetwork.sendShepherdPastureOutline(player, Optional.empty());
            MoreVillagersNetwork.sendSelectedVillagerHud(player, true, true, water, villagerTitle(villager), "");
            return;
        }
        MoreVillagersNetwork.sendFarmerFieldOutline(player, Optional.empty());
        MoreVillagersNetwork.sendShepherdPastureOutline(player, Optional.empty());
        if (mode == VillagerAssignmentMode.PROFESSION) {
            Optional<net.minecraft.core.GlobalPos> job = villager.getBrain().getMemory(MemoryModuleType.JOB_SITE);
            boolean jobInCurrentDimension = job.map(current -> current.dimension().equals(player.serverLevel().dimension())).orElse(true);
            MoreVillagersNetwork.sendSelectedVillagerHud(player, true, jobInCurrentDimension, job.map(net.minecraft.core.GlobalPos::pos), villagerTitle(villager), farmerCropName(villager));
            return;
        }
        Optional<net.minecraft.core.GlobalPos> home = villager.getBrain().getMemory(MemoryModuleType.HOME);
        boolean homeInCurrentDimension = home.map(currentHome -> currentHome.dimension().equals(player.serverLevel().dimension())).orElse(true);
        MoreVillagersNetwork.sendSelectedVillagerHud(player, true, homeInCurrentDimension, home.map(net.minecraft.core.GlobalPos::pos), villagerTitle(villager), farmerCropName(villager));
    }

    private static void clearSelectedVillagerHud(ServerPlayer player) {
        MoreVillagersNetwork.sendFarmerFieldOutline(player, Optional.empty());
        MoreVillagersNetwork.sendShepherdPastureOutline(player, Optional.empty());
        MoreVillagersNetwork.sendSelectedVillagerHud(player, false, true, Optional.empty(), "", "");
    }

    private static String villagerTitle(Villager villager) {
        return villager.hasCustomName() ? villager.getName().getString() : "";
    }

    private static String farmerCropName(Villager villager) {
        if (villager.getVillagerData().getProfession() != VillagerProfession.FARMER) return "";
        return villager.getCapability(McVillagerWorkInventoryCapability.CAPABILITY).resolve()
                .flatMap(McVillagerWorkInventory::farmerCrop)
                .map(crop -> switch (crop) {
                    case WHEAT -> "Пшеница";
                    case CARROT -> "Морковь";
                    case POTATO -> "Картофель";
                    case BEETROOT -> "Свёкла";
                }).orElse("не выбрана");
    }

    private static Optional<Villager> findCurrentOwner(ServerLevel level, Villager selectedVillager, BlockPos bedPos) {
        for (Entity entity : level.getAllEntities()) {
            if (entity instanceof Villager villager
                    && !villager.getUUID().equals(selectedVillager.getUUID())
                    && VillagerHomeAssignment.ownsBed(villager.getBrain().getMemory(MemoryModuleType.HOME), level.dimension(), bedPos)) {
                return Optional.of(villager);
            }
        }
        return Optional.empty();
    }

    private static Optional<Villager> findJobOwner(ServerLevel level, Villager selectedVillager, BlockPos jobPos) {
        for (Entity entity : level.getAllEntities()) {
            if (entity instanceof Villager villager && !villager.getUUID().equals(selectedVillager.getUUID())
                    && villager.getBrain().getMemory(MemoryModuleType.JOB_SITE)
                    .filter(job -> job.dimension().equals(level.dimension()) && job.pos().equals(jobPos)).isPresent()) return Optional.of(villager);
        }
        return Optional.empty();
    }

    private static void addGlow(ServerPlayer player, Villager villager) {
        GLOWING_VILLAGERS.compute(villager.getUUID(), (villagerId, currentGlow) -> {
            if (currentGlow == null) {
                boolean wasGlowing = villager.hasGlowingTag();
                villager.setGlowingTag(true);
                String oldTeam = null;
                VillagerAssignmentMode mode = ASSIGNMENT_MODES.modeFor(player.getUUID());
                if (mode != VillagerAssignmentMode.BED) {
                    String name = villager.getScoreboardName();
                    PlayerTeam previous = player.server.getScoreboard().getPlayersTeam(name);
                    oldTeam = previous == null ? "" : previous.getName();
                    player.server.getScoreboard().addPlayerToTeam(name, selectionTeam(player, mode));
                }
                return new GlowState(wasGlowing, 1, oldTeam);
            }
            return new GlowState(currentGlow.wasGlowing(), currentGlow.selectionCount() + 1, currentGlow.oldTeam());
        });
    }

    private static void updateGlowForMode(ServerPlayer player, Villager villager, VillagerAssignmentMode mode) {
        GLOWING_VILLAGERS.computeIfPresent(villager.getUUID(), (villagerId, currentGlow) -> {
            String name = villager.getScoreboardName();
            if (mode != VillagerAssignmentMode.BED && currentGlow.oldTeam() == null) {
                PlayerTeam previous = player.server.getScoreboard().getPlayersTeam(name);
                String oldTeam = previous == null ? "" : previous.getName();
                player.server.getScoreboard().addPlayerToTeam(name, selectionTeam(player, mode));
                return new GlowState(currentGlow.wasGlowing(), currentGlow.selectionCount(), oldTeam);
            }
            if (mode != VillagerAssignmentMode.BED) {
                player.server.getScoreboard().removePlayerFromTeam(name);
                player.server.getScoreboard().addPlayerToTeam(name, selectionTeam(player, mode));
                return currentGlow;
            }
            if (mode == VillagerAssignmentMode.BED && currentGlow.oldTeam() != null) {
                player.server.getScoreboard().removePlayerFromTeam(name);
                if (!currentGlow.oldTeam().isEmpty()) {
                    PlayerTeam previous = player.server.getScoreboard().getPlayerTeam(currentGlow.oldTeam());
                    if (previous != null) {
                        player.server.getScoreboard().addPlayerToTeam(name, previous);
                    }
                }
                return new GlowState(currentGlow.wasGlowing(), currentGlow.selectionCount(), null);
            }
            return currentGlow;
        });
    }

    private static PlayerTeam selectionTeam(ServerPlayer player, VillagerAssignmentMode mode) {
        String teamName = mode == VillagerAssignmentMode.FIELD ? "mc_field_selection" : mode == VillagerAssignmentMode.PASTURE ? "mc_pasture_selection" : "mc_profession_selection";
        ChatFormatting color = mode == VillagerAssignmentMode.FIELD ? ChatFormatting.YELLOW : mode == VillagerAssignmentMode.PASTURE ? ChatFormatting.GREEN : ChatFormatting.AQUA;
        PlayerTeam team = player.server.getScoreboard().getPlayerTeam(teamName);
        if (team == null) {
            team = player.server.getScoreboard().addPlayerTeam(teamName);
            team.setColor(color);
        }
        return team;
    }

    private static void removeGlow(MinecraftServer server, UUID villagerId) {
        GLOWING_VILLAGERS.computeIfPresent(villagerId, (id, currentGlow) -> {
            if (currentGlow.selectionCount() > 1) {
                return new GlowState(currentGlow.wasGlowing(), currentGlow.selectionCount() - 1, currentGlow.oldTeam());
            }
            findVillager(server, villagerId).ifPresent(villager -> { villager.setGlowingTag(currentGlow.wasGlowing()); if (currentGlow.oldTeam()!=null) { server.getScoreboard().removePlayerFromTeam(villager.getScoreboardName()); if (!currentGlow.oldTeam().isEmpty()) { PlayerTeam previous=server.getScoreboard().getPlayerTeam(currentGlow.oldTeam()); if(previous!=null) server.getScoreboard().addPlayerToTeam(villager.getScoreboardName(), previous); } } });
            return null;
        });
    }

    private static Optional<Villager> findVillager(MinecraftServer server, UUID villagerId) {
        for (ServerLevel level : server.getAllLevels()) {
            Entity entity = level.getEntity(villagerId);
            if (entity instanceof Villager villager) {
                return Optional.of(villager);
            }
        }
        return Optional.empty();
    }

    private record SelectedVillager(VillagerBedSelection selection, net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension) {
    }

    private record GlowState(boolean wasGlowing, int selectionCount, String oldTeam) {
    }
}
