package com.rykunv.mc_more_villagers_mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Lets ordinary villager navigation pass wooden gates and trapdoors without touching redstone blocks. */
@Mod.EventBusSubscriber(modid = MoreVillagersMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class McVillagerAccessBlockEvents {
    private static final Map<UUID, OpenedBlock> OPENED = new HashMap<>();
    private static final long MIN_OPEN_TICKS = 40L;
    private McVillagerAccessBlockEvents() {}

    @SubscribeEvent public static void onVillagerTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof Villager villager) || villager.level().isClientSide() || villager.isBaby() || !(villager.level() instanceof ServerLevel level)) return;
        closeWhenSafe(level, villager);
        if (villager.tickCount % 5 != 0 || OPENED.containsKey(villager.getUUID())) return;
        Path path = villager.getBrain().getMemory(MemoryModuleType.PATH).orElse(null);
        BlockPos target = villager.getBrain().getMemory(MemoryModuleType.WALK_TARGET).map(WalkTarget::getTarget).map(t -> t.currentBlockPosition()).orElse(null);
        BlockPos block = path == null || path.isDone() ? null : closedAccessBlockOnPath(level, path);
        if (block == null && target != null) block = closedAccessBlockDirectlyAhead(level, villager, target);
        if (block == null) return;
        BlockState state = level.getBlockState(block);
        setOpen(level, block, state, true);
        OPENED.put(villager.getUUID(), new OpenedBlock(block, level.getGameTime()));
        McFarmerDiagnostics.trace(villager, "открыл " + (state.getBlock() instanceof FenceGateBlock ? "калитку" : "люк") + " для маршрута");
    }

    private static BlockPos closedAccessBlockOnPath(ServerLevel level, Path path) {
        for (Node node : new Node[]{path.getPreviousNode(), path.getNextNode()}) {
            if (node == null) continue;
            BlockPos pos = node.asBlockPos();
            BlockState state = level.getBlockState(pos);
            boolean wooden = state.getBlock() instanceof FenceGateBlock || (state.getBlock() instanceof TrapDoorBlock && !state.is(Blocks.IRON_TRAPDOOR));
            boolean closed = state.hasProperty(BlockStateProperties.OPEN) && !state.getValue(BlockStateProperties.OPEN);
            if (McVillagerAccessBlockPolicy.shouldOpen(wooden, closed, true, true)) return pos.immutable();
        }
        return null;
    }
    /** Pathfinding stops before a closed gate; then inspect only the adjacent block toward its target. */
    private static BlockPos closedAccessBlockDirectlyAhead(ServerLevel level, Villager villager, BlockPos target) {
        Direction direction = Direction.getNearest(target.getX() - villager.getX(), 0.0D, target.getZ() - villager.getZ());
        BlockPos base = villager.blockPosition().relative(direction);
        for (BlockPos candidate : new BlockPos[]{base, base.above()}) {
            BlockState state = level.getBlockState(candidate);
            boolean wooden = state.getBlock() instanceof FenceGateBlock || (state.getBlock() instanceof TrapDoorBlock && !state.is(Blocks.IRON_TRAPDOOR));
            boolean closed = state.hasProperty(BlockStateProperties.OPEN) && !state.getValue(BlockStateProperties.OPEN);
            if (McVillagerAccessBlockPolicy.shouldOpen(wooden, closed, true, true)) return candidate;
        }
        return null;
    }

    private static void closeWhenSafe(ServerLevel level, Villager owner) {
        OpenedBlock opened = OPENED.get(owner.getUUID()); if (opened == null || level.getGameTime() - opened.openedAt < MIN_OPEN_TICKS) return;
        BlockState state = level.getBlockState(opened.position);
        boolean ownerPassed = owner.distanceToSqr(Vec3.atCenterOf(opened.position)) > 9D;
        boolean noFollowers = level.getEntitiesOfClass(Villager.class, new net.minecraft.world.phys.AABB(opened.position).inflate(2.5D), v -> !v.getUUID().equals(owner.getUUID())).isEmpty();
        if (McVillagerAccessBlockPolicy.shouldClose(true, ownerPassed, noFollowers)) {
            if (state.hasProperty(BlockStateProperties.OPEN) && state.getValue(BlockStateProperties.OPEN)) setOpen(level, opened.position, state, false);
            OPENED.remove(owner.getUUID()); McFarmerDiagnostics.trace(owner, "закрыл проход после маршрута");
        }
    }
    private static void setOpen(ServerLevel level, BlockPos position, BlockState state, boolean open) {
        level.setBlock(position, state.setValue(BlockStateProperties.OPEN, open), 10);
        boolean gate = state.getBlock() instanceof FenceGateBlock;
        level.playSound(null, position, gate ? (open ? net.minecraft.sounds.SoundEvents.FENCE_GATE_OPEN : net.minecraft.sounds.SoundEvents.FENCE_GATE_CLOSE)
                : (open ? net.minecraft.sounds.SoundEvents.WOODEN_TRAPDOOR_OPEN : net.minecraft.sounds.SoundEvents.WOODEN_TRAPDOOR_CLOSE), net.minecraft.sounds.SoundSource.BLOCKS, 1.0F, 1.0F);
    }
    private record OpenedBlock(BlockPos position, long openedAt) {}
}
