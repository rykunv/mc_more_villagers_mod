package com.rykunv.mc_more_villagers_mod;

import net.minecraft.core.BlockPos;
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
        BlockPos target = villager.getBrain().getMemory(MemoryModuleType.WALK_TARGET).map(WalkTarget::getTarget).map(t -> t.currentBlockPosition()).orElse(null);
        if (target == null) return;
        BlockPos block = nearestClosedAccessBlock(level, villager, target);
        if (block == null) return;
        BlockState state = level.getBlockState(block);
        level.setBlock(block, state.setValue(BlockStateProperties.OPEN, true), 10);
        OPENED.put(villager.getUUID(), new OpenedBlock(block, level.getGameTime()));
        McFarmerDiagnostics.trace(villager, "открыл " + (state.getBlock() instanceof FenceGateBlock ? "калитку" : "люк") + " для маршрута");
    }

    private static BlockPos nearestClosedAccessBlock(ServerLevel level, Villager villager, BlockPos target) {
        BlockPos origin = villager.blockPosition(); BlockPos best = null; double bestDistance = Double.MAX_VALUE;
        Vec3 movement = Vec3.atCenterOf(target).subtract(villager.position());
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-2, -1, -2), origin.offset(2, 2, 2))) {
            BlockState state = level.getBlockState(pos);
            boolean wooden = state.getBlock() instanceof FenceGateBlock || (state.getBlock() instanceof TrapDoorBlock && !state.is(Blocks.IRON_TRAPDOOR));
            boolean closed = state.hasProperty(BlockStateProperties.OPEN) && !state.getValue(BlockStateProperties.OPEN);
            Vec3 direction = Vec3.atCenterOf(pos).subtract(villager.position());
            boolean toward = direction.dot(movement) > 0;
            double distance = direction.lengthSqr();
            if (McVillagerAccessBlockPolicy.shouldOpen(wooden, closed, toward, distance <= 9D) && distance < bestDistance) { best = pos.immutable(); bestDistance = distance; }
        }
        return best;
    }

    private static void closeWhenSafe(ServerLevel level, Villager owner) {
        OpenedBlock opened = OPENED.get(owner.getUUID()); if (opened == null || level.getGameTime() - opened.openedAt < MIN_OPEN_TICKS) return;
        BlockState state = level.getBlockState(opened.position);
        boolean ownerPassed = owner.distanceToSqr(Vec3.atCenterOf(opened.position)) > 9D;
        boolean noFollowers = level.getEntitiesOfClass(Villager.class, new net.minecraft.world.phys.AABB(opened.position).inflate(2.5D), v -> !v.getUUID().equals(owner.getUUID())).isEmpty();
        if (McVillagerAccessBlockPolicy.shouldClose(true, ownerPassed, noFollowers)) {
            if (state.hasProperty(BlockStateProperties.OPEN) && state.getValue(BlockStateProperties.OPEN)) level.setBlock(opened.position, state.setValue(BlockStateProperties.OPEN, false), 10);
            OPENED.remove(owner.getUUID()); McFarmerDiagnostics.trace(owner, "закрыл проход после маршрута");
        }
    }
    private record OpenedBlock(BlockPos position, long openedAt) {}
}
