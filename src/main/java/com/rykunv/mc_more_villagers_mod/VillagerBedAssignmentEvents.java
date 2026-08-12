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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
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

    private VillagerBedAssignmentEvents() {
    }

    @SubscribeEvent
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
            sendFeedback(player, BedAssignmentFeedback.cancelled());
            return;
        }

        clearSelection(player.server, player.getUUID());
        SELECTED_VILLAGERS.put(player.getUUID(), new SelectedVillager(
                VillagerBedSelection.select(Optional.empty(), villager.getUUID(), gameTime).orElseThrow(),
                villager.level().dimension()
        ));
        addGlow(villager);
        sendFeedback(player, BedAssignmentFeedback.selected());
    }

    @SubscribeEvent
    public static void assignBed(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player)
                || event.getHand() != InteractionHand.MAIN_HAND
                || !isSneakingWithEmptyMainHand(player)) {
            return;
        }

        Optional<UUID> selectedVillager = selectedVillager(player, player.serverLevel().getGameTime());
        if (selectedVillager.isEmpty()) {
            return;
        }

        BlockPos bedPos = resolveBedPoiPosition(player.serverLevel(), event.getPos());
        if (bedPos == null) {
            return;
        }

        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        Entity entity = player.serverLevel().getEntity(selectedVillager.get());
        if (!(entity instanceof Villager villager) || !canChangeHome(villager)) {
            clearSelection(player.server, player.getUUID());
            sendFeedback(player, BedAssignmentFeedback.villagerUnavailable());
            return;
        }

        boolean releasingHome = VillagerHomeAssignment.isCurrentHome(villager.getBrain().getMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.HOME), player.serverLevel().dimension(), bedPos);
        boolean changed = VillagerHomeAssignment.assignOrRelease(player.serverLevel(), villager, bedPos);
        clearSelection(player.server, player.getUUID());
        if (!changed) {
            sendFeedback(player, BedAssignmentFeedback.bedUnavailable(bedPos));
        } else if (releasingHome) {
            sendFeedback(player, BedAssignmentFeedback.released(bedPos));
        } else {
            sendFeedback(player, BedAssignmentFeedback.assigned(bedPos));
        }
    }

    public static void cancelSelection(ServerPlayer player) {
        if (clearSelection(player.server, player.getUUID())) {
            sendFeedback(player, BedAssignmentFeedback.cancelled());
        }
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
        }
    }

    @SubscribeEvent
    public static void clearSelectionOnDimensionChange(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            clearSelection(player.server, player.getUUID());
        }
    }

    @SubscribeEvent
    public static void clearSelectionWhenVillagerLeaves(EntityLeaveLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof Villager villager)) {
            return;
        }

        GlowState glow = GLOWING_VILLAGERS.remove(villager.getUUID());
        if (glow != null) {
            villager.setGlowingTag(glow.wasGlowing());
        }
        SELECTED_VILLAGERS.entrySet().removeIf(entry -> entry.getValue().selection().villagerId().equals(villager.getUUID()));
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

    private static void addGlow(Villager villager) {
        GLOWING_VILLAGERS.compute(villager.getUUID(), (villagerId, currentGlow) -> {
            if (currentGlow == null) {
                boolean wasGlowing = villager.hasGlowingTag();
                villager.setGlowingTag(true);
                return new GlowState(wasGlowing, 1);
            }
            return new GlowState(currentGlow.wasGlowing(), currentGlow.selectionCount() + 1);
        });
    }

    private static void removeGlow(MinecraftServer server, UUID villagerId) {
        GLOWING_VILLAGERS.computeIfPresent(villagerId, (id, currentGlow) -> {
            if (currentGlow.selectionCount() > 1) {
                return new GlowState(currentGlow.wasGlowing(), currentGlow.selectionCount() - 1);
            }
            findVillager(server, villagerId).ifPresent(villager -> villager.setGlowingTag(currentGlow.wasGlowing()));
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

    private record GlowState(boolean wasGlowing, int selectionCount) {
    }
}
