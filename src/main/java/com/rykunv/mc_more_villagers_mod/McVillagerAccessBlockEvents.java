package com.rykunv.mc_more_villagers_mod;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Extends vanilla {@code InteractWithDoor} lifecycle to wooden gates and trapdoors. */
@Mod.EventBusSubscriber(modid = MoreVillagersMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class McVillagerAccessBlockEvents {
    private static final Map<UUID, Set<BlockPos>> PASSAGES_TO_CLOSE = new HashMap<>();

    private McVillagerAccessBlockEvents() {}

    @SubscribeEvent
    public static void onVillagerTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof Villager villager)
                || villager.level().isClientSide()
                || villager.isBaby()
                || !(villager.level() instanceof ServerLevel level)) return;

        Set<BlockPos> activeNodes = activePathNodes(villager);
        openActivePassages(level, villager, activeNodes);
        closePassedPassages(level, villager, activeNodes);
    }

    private static void openActivePassages(ServerLevel level, Villager villager, Set<BlockPos> activeNodes) {
        for (BlockPos position : activeNodes) {
            BlockState state = level.getBlockState(position);
            if (!isWoodenAccessBlock(state)) continue;
            boolean closed = !state.getValue(BlockStateProperties.OPEN);
            if (McVillagerAccessBlockPolicy.shouldOpen(true, closed)) {
                setOpen(level, position, state, true);
                McFarmerDiagnostics.trace(villager, "открыл " + passageName(state) + " на своём маршруте");
            }
            PASSAGES_TO_CLOSE.computeIfAbsent(villager.getUUID(), ignored -> new HashSet<>()).add(position.immutable());
        }
    }

    private static void closePassedPassages(ServerLevel level, Villager owner, Set<BlockPos> ownerActiveNodes) {
        Set<BlockPos> passages = PASSAGES_TO_CLOSE.get(owner.getUUID());
        if (passages == null) return;
        passages.removeIf(position -> {
            if (ownerActiveNodes.contains(position)) return false;
            // Vanilla forgets a door if the owner is already more than 3 blocks away.
            if (!position.closerToCenterThan(owner.position(), 3.0D)) return true;
            BlockState state = level.getBlockState(position);
            if (!isWoodenAccessBlock(state)) return true;
            boolean followerUsesPassage = otherVillagerUses(level, owner, position);
            if (!McVillagerAccessBlockPolicy.shouldClose(true, false, followerUsesPassage)) return false;
            if (state.getValue(BlockStateProperties.OPEN)) {
                setOpen(level, position, state, false);
                McFarmerDiagnostics.trace(owner, "закрыл " + passageName(state) + " после прохода");
            }
            return true;
        });
        if (passages.isEmpty()) PASSAGES_TO_CLOSE.remove(owner.getUUID());
    }

    private static boolean otherVillagerUses(ServerLevel level, Villager owner, BlockPos position) {
        return level.getEntitiesOfClass(Villager.class, owner.getBoundingBox().inflate(2.0D),
                        villager -> !villager.getUUID().equals(owner.getUUID()))
                .stream().anyMatch(villager -> activePathNodes(villager).contains(position));
    }

    private static Set<BlockPos> activePathNodes(Villager villager) {
        Path path = villager.getBrain().getMemory(MemoryModuleType.PATH).orElse(null);
        if (path == null || path.isDone()) return Set.of();
        Set<BlockPos> result = new HashSet<>(2);
        addNode(result, path.getPreviousNode());
        addNode(result, path.getNextNode());
        return result;
    }

    private static void addNode(Set<BlockPos> result, Node node) {
        if (node != null) result.add(node.asBlockPos().immutable());
    }

    private static boolean isWoodenAccessBlock(BlockState state) {
        return (state.getBlock() instanceof FenceGateBlock
                || (state.getBlock() instanceof TrapDoorBlock && !state.is(Blocks.IRON_TRAPDOOR)))
                && state.hasProperty(BlockStateProperties.OPEN);
    }

    private static String passageName(BlockState state) {
        return state.getBlock() instanceof FenceGateBlock ? "калитку" : "люк";
    }

    private static void setOpen(ServerLevel level, BlockPos position, BlockState state, boolean open) {
        if (state.getValue(BlockStateProperties.OPEN) == open) return;
        level.setBlock(position, state.setValue(BlockStateProperties.OPEN, open), 10);
        boolean gate = state.getBlock() instanceof FenceGateBlock;
        level.playSound(null, position,
                gate ? (open ? SoundEvents.FENCE_GATE_OPEN : SoundEvents.FENCE_GATE_CLOSE)
                        : (open ? SoundEvents.WOODEN_TRAPDOOR_OPEN : SoundEvents.WOODEN_TRAPDOOR_CLOSE),
                SoundSource.BLOCKS, 1.0F, 1.0F);
        level.gameEvent(null, open ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, position);
    }
}
