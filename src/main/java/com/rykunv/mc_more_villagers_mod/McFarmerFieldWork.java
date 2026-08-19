package com.rykunv.mc_more_villagers_mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.core.particles.ParticleTypes;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** Small server-side worker that tends only the farmer's explicitly assigned field. */
public final class McFarmerFieldWork {
    private static final double ACTION_DISTANCE_SQUARED = 6.25D;
    private static final long WALK_TIMEOUT_TICKS = 200L;
    private static final Map<java.util.UUID, Set<Long>> UNREACHABLE_THIS_WORK_PERIOD = new HashMap<>();
    private McFarmerFieldWork() {}

    public static ItemStack activeItem(Villager villager, McVillagerWorkInventory inventory) {
        if (!(villager.level() instanceof ServerLevel level) || !canWork(villager, level)) return ItemStack.EMPTY;
        Target pending = targetFromState(inventory.farmerWorkState().orElse(null));
        if (pending != null) {
            if (pending.action() == McFarmerFieldAction.PLANT) return new ItemStack(pending.crop().seed());
            if (pending.action() == McFarmerFieldAction.HARVEST) return new ItemStack(pending.crop().produce());
        }
        ItemStack hoe = firstHoe(inventory, villager.getVillagerData().getLevel());
        return hoe.isEmpty() ? ItemStack.EMPTY : hoe.copyWithCount(1);
    }

    public static void tick(Villager villager, McVillagerWorkInventory inventory) {
        if (!(villager.level() instanceof ServerLevel level) || !canWork(villager, level)) {
            if (inventory.farmerWorkState().isPresent()) clearWorkWalkTarget(villager);
            inventory.clearFarmerWorkState();
            UNREACHABLE_THIS_WORK_PERIOD.remove(villager.getUUID());
            return;
        }
        Optional<McFarmerField> field = inventory.farmerField();
        if (field.isEmpty()) return;
        Crop crop = preferredCrop(villager, inventory).orElse(null);
        if (crop == null) return;
        McFarmerWorkState state = inventory.farmerWorkState().orElse(null);
        Target pending = targetFromState(state);
        if (state != null && pending == null) { inventory.clearFarmerWorkState(); clearWorkWalkTarget(villager); return; }
        if (pending != null) {
            if (!isStillValid(level, pending, inventory, villager.getVillagerData().getLevel())) {
                McFarmerDiagnostics.trace(villager, "отмена " + pending.action() + " у " + McFarmerDiagnostics.pos(pending.position()) + ": цель больше не подходит");
                inventory.clearFarmerWorkState();
                clearWorkWalkTarget(villager);
                return;
            }
            if (villager.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(pending.position())) > ACTION_DISTANCE_SQUARED) {
                if (state.isWalking() && level.getGameTime() - state.walkStartedAtGameTime() >= WALK_TIMEOUT_TICKS) {
                    McFarmerDiagnostics.trace(villager, "таймаут пути к " + McFarmerDiagnostics.pos(pending.position()));
                    markUnreachable(villager, pending.position());
                    inventory.clearFarmerWorkState();
                    clearWorkWalkTarget(villager);
                    return;
                }
                ensureWorkWalkTarget(villager, pending);
                return;
            }
            if (state.isWalking()) {
                McFarmerDiagnostics.trace(villager, "прибыл к " + pending.action() + " у " + McFarmerDiagnostics.pos(pending.position()) + "; начинаю действие");
                inventory.setFarmerWorkState(stateFor(pending, level.getGameTime() + delayFor(inventory, villager.getVillagerData().getLevel(), pending.action())));
                return;
            }
            if (level.getGameTime() >= state.completesAtGameTime()) {
                McFarmerDiagnostics.trace(villager, "выполняю " + pending.action() + " у " + McFarmerDiagnostics.pos(pending.position()));
                perform(level, villager, inventory, pending);
                inventory.clearFarmerWorkState();
                clearWorkWalkTarget(villager);
                if (McFarmerWorkContinuationPolicy.shouldSelectNextImmediately(pending.action())) {
                    startNextWork(villager, level, inventory, field.orElseThrow(), crop);
                }
            }
            return;
        }
        if (villager.tickCount % 20 != 0) return;
        startNextWork(villager, level, inventory, field.orElseThrow(), crop);
    }

    /** Selects the next task immediately after an action, or during the regular idle scan. */
    private static void startNextWork(Villager villager, ServerLevel level, McVillagerWorkInventory inventory, McFarmerField field, Crop crop) {
        Set<Long> unreachable = UNREACHABLE_THIS_WORK_PERIOD.computeIfAbsent(villager.getUUID(), ignored -> new HashSet<>());
        Target target = findTarget(level, field, crop, inventory, villager.getVillagerData().getLevel(), unreachable).orElse(null);
        if (target == null) {
            McFarmerDiagnostics.trace(villager, "задач на поле нет; маршрут оставлен ванильному AI");
            return;
        }
        Optional<BlockPos> walkTarget = findReachableWorkWalkTarget(villager, level, target);
        if (walkTarget.isEmpty()) {
            McFarmerDiagnostics.trace(villager, "нет пути для " + target.action() + " у " + McFarmerDiagnostics.pos(target.position()));
            markUnreachable(villager, target.position());
            return;
        }
        McFarmerDiagnostics.trace(villager, "выбрана задача " + target.action() + " у " + McFarmerDiagnostics.pos(target.position())
                + "; точка пути " + McFarmerDiagnostics.pos(walkTarget.orElseThrow()));
        inventory.setFarmerWorkState(stateFor(target, -level.getGameTime() - 1L));
        setWorkWalkTarget(villager, walkTarget.orElseThrow());
    }

    /** True only while the villager's own WORK activity may run an assigned mod field. */
    public static boolean canRunBehavior(Villager villager, ServerLevel level, McVillagerWorkInventory inventory) {
        return inventory.farmerField().isPresent() && canWork(villager, level);
    }

    /** Stops only a route that belongs to an unfinished mod field action. */
    public static void stopBehavior(Villager villager, McVillagerWorkInventory inventory) {
        if (inventory.farmerWorkState().isPresent()) clearWorkWalkTarget(villager);
        inventory.clearFarmerWorkState();
        UNREACHABLE_THIS_WORK_PERIOD.remove(villager.getUUID());
    }

    private static boolean canWork(Villager villager, ServerLevel level) {
        net.minecraft.world.entity.ai.Brain<Villager> brain = villager.getBrain();
        return villager.getVillagerData().getProfession() == net.minecraft.world.entity.npc.VillagerProfession.FARMER
                && level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)
                && !villager.isSleeping() && villager.getTradingPlayer() == null
                && brain.isActive(net.minecraft.world.entity.schedule.Activity.WORK)
                && !brain.isActive(net.minecraft.world.entity.schedule.Activity.PANIC)
                && !brain.isActive(net.minecraft.world.entity.schedule.Activity.RAID)
                && !brain.isActive(net.minecraft.world.entity.schedule.Activity.HIDE)
                && brain.getMemory(MemoryModuleType.JOB_SITE).isPresent();
    }

    private static Optional<Target> findTarget(ServerLevel level, McFarmerField field, Crop crop, McVillagerWorkInventory inventory, int villagerLevel, Set<Long> unreachable) {
        McFarmerCrop retiring = inventory.retiringFarmerCrop().orElse(null);
        if (retiring != null) {
            Crop retiringCrop = new Crop(retiring.seed(), retiring.produce(), retiring.block());
            boolean oldPlantsRemain = false;
            for (int x = field.minX(); x <= field.maxX(); x++) for (int z = field.minZ(); z <= field.maxZ(); z++) {
                BlockPos ground = surface(level, x, z);
                for (BlockPos cropPos : List.of(ground, ground.above())) {
                    if (!field.allowsCropAt(cropPos)) continue;
                    BlockState state = level.getBlockState(cropPos);
                    if (state.is(retiringCrop.block())) {
                        oldPlantsRemain = true;
                        Target candidate = harvestTarget(level, cropPos, retiringCrop, inventory, villagerLevel, false);
                        if (candidate != null && !unreachable.contains(candidate.position().asLong())) return Optional.of(candidate);
                    }
                }
            }
            if (!oldPlantsRemain) inventory.clearRetiringFarmerCrop();
            else return Optional.empty();
        }
        for (McFarmerFieldAction action : McFarmerFieldAction.workOrder()) {
            for (int x = field.minX(); x <= field.maxX(); x++) for (int z = field.minZ(); z <= field.maxZ(); z++) {
                BlockPos ground = surface(level, x, z);
                if (action == McFarmerFieldAction.HARVEST) {
                    for (BlockPos cropPos : List.of(ground, ground.above())) {
                        if (!field.allowsCropAt(cropPos)) continue;
                        Target candidate = targetAt(level, cropPos, crop, action, inventory, villagerLevel);
                        if (candidate != null && !unreachable.contains(candidate.position().asLong())) return Optional.of(candidate);
                    }
                } else {
                    if (!field.contains(ground)) continue;
                    Target candidate = targetAt(level, ground, crop, action, inventory, villagerLevel);
                    if (candidate != null && !unreachable.contains(candidate.position().asLong())) return Optional.of(candidate);
                }
            }
        }
        return Optional.empty();
    }

    /** Crops do not block the motion heightmap, therefore this intentionally returns the soil below them. */
    private static BlockPos surface(ServerLevel level, int x, int z) {
        return new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1, z);
    }

    private static void markUnreachable(Villager villager, BlockPos pos) {
        UNREACHABLE_THIS_WORK_PERIOD.computeIfAbsent(villager.getUUID(), ignored -> new HashSet<>()).add(pos.asLong());
    }

    /** Chooses a reachable standing cell next to the work block, never the block being tilled or harvested. */
    private static Optional<BlockPos> findReachableWorkWalkTarget(Villager villager, ServerLevel level, Target target) {
        return findReachableWalkTarget(villager, level,
                McFarmerNavigationTargets.aroundWorkTarget(target.action(), target.position()));
    }

    private static Optional<BlockPos> findReachableWalkTarget(Villager villager, ServerLevel level, List<BlockPos> candidates) {
        for (BlockPos candidate : candidates) {
            if (!isSafeStandingPosition(level, candidate)) continue;
            net.minecraft.world.level.pathfinder.Path path = villager.getNavigation().createPath(candidate, 0);
            if (path != null && path.canReach()) return Optional.of(candidate);
        }
        return Optional.empty();
    }

    private static boolean isSafeStandingPosition(ServerLevel level, BlockPos position) {
        return McFarmerWalkability.isPassable(level, position)
                && McFarmerWalkability.isPassable(level, position.above());
    }

    private static void ensureWorkWalkTarget(Villager villager, Target target) {
        findReachableWorkWalkTarget(villager, (ServerLevel) villager.level(), target)
                .ifPresent(position -> setWorkWalkTarget(villager, position));
    }

    private static void setWorkWalkTarget(Villager villager, BlockPos position) {
        Optional<BlockPos> current = villager.getBrain().getMemory(MemoryModuleType.WALK_TARGET)
                .map(WalkTarget::getTarget).map(tracker -> tracker.currentBlockPosition());
        if (!McFarmerWalkTargetPolicy.shouldWrite(position, current)) return;
        current.ifPresent(old -> McFarmerDiagnostics.trace(villager, "ванильная цель " + McFarmerDiagnostics.pos(old)
                + " заменена целью поля " + McFarmerDiagnostics.pos(position)));
        if (current.isEmpty()) McFarmerDiagnostics.trace(villager, "установлена цель поля " + McFarmerDiagnostics.pos(position));
        villager.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(position, 0.55F, 1));
    }

    private static void clearWorkWalkTarget(Villager villager) {
        McFarmerDiagnostics.trace(villager, "очищена цель маршрута модовой работы");
        villager.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
    }

    private static boolean isStillValid(ServerLevel level, Target target, McVillagerWorkInventory inventory, int villagerLevel) {
        if (target.action() == McFarmerFieldAction.HARVEST) {
            BlockState state = level.getBlockState(target.position());
            if (!(state.getBlock() instanceof CropBlock cropBlock) || !cropBlock.isMaxAge(state)) return false;
            if (!McFarmerHarvestValidation.isExpectedMatureCrop(
                    BuiltInRegistries.BLOCK.getKey(target.crop().block()),
                    BuiltInRegistries.BLOCK.getKey(state.getBlock()), true)) return false;
            return canFitAll(inventory, villagerLevel, Block.getDrops(state, level, target.position(), null));
        }
        return targetAt(level, target.action() == McFarmerFieldAction.PLANT ? target.position().below() : target.position(), target.crop(), target.action(), inventory, villagerLevel) != null;
    }

    private static int delayFor(McVillagerWorkInventory inventory, int villagerLevel, McFarmerFieldAction action) {
        if (action == McFarmerFieldAction.PLANT) return McFarmerActionTiming.plantTicks(villagerLevel);
        if (action == McFarmerFieldAction.HARVEST) return McFarmerActionTiming.harvestTicks(villagerLevel);
        ItemStack hoe = firstHoe(inventory, villagerLevel);
        return hoe.isEmpty() ? McFarmerHoeWorkTime.delayTicks(net.minecraft.resources.ResourceLocation.withDefaultNamespace("wooden_hoe"))
                : McFarmerHoeWorkTime.delayTicks(BuiltInRegistries.ITEM.getKey(hoe.getItem()));
    }

    private static Target targetAt(ServerLevel level, BlockPos ground, Crop crop, McFarmerFieldAction action, McVillagerWorkInventory inventory, int villagerLevel) {
        BlockState state = level.getBlockState(ground);
        if (action == McFarmerFieldAction.HARVEST) return harvestTarget(level, ground, crop, inventory, villagerLevel, false);
        if (action == McFarmerFieldAction.PLANT && state.is(Blocks.FARMLAND) && level.getBlockState(ground.above()).isAir()
                && count(inventory, crop.seed(), villagerLevel) > 0) return new Target(action, ground.above(), crop);
        if (action == McFarmerFieldAction.TILL && hasHoe(inventory, villagerLevel) && level.getBlockState(ground.above()).isAir()
                && (state.is(Blocks.DIRT) || state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.DIRT_PATH) || state.is(Blocks.COARSE_DIRT))) return new Target(action, ground, crop);
        return null;
    }

    private static Target harvestTarget(ServerLevel level, BlockPos ground, Crop crop, McVillagerWorkInventory inventory, int villagerLevel, boolean requiresSeed) {
        BlockState state = level.getBlockState(ground);
        if (!state.is(crop.block()) || !(state.getBlock() instanceof CropBlock cropBlock) || !cropBlock.isMaxAge(state)
                || (requiresSeed && count(inventory, crop.seed(), villagerLevel) <= 0)) return null;
        List<ItemStack> drops = Block.getDrops(state, level, ground, null);
        return canFitAll(inventory, villagerLevel, drops) ? new Target(McFarmerFieldAction.HARVEST, ground, crop) : null;
    }

    private static void perform(ServerLevel level, Villager villager, McVillagerWorkInventory inventory, Target target) {
        switch (target.action()) {
            case HARVEST -> harvest(level, villager, inventory, target.position());
            case PLANT -> plant(level, villager, inventory, target);
            case TILL -> till(level, villager, inventory, target.position());
            case NONE -> { }
        }
    }

    private static void harvest(ServerLevel level, Villager villager, McVillagerWorkInventory inventory, BlockPos pos) {
        BlockState harvested = level.getBlockState(pos);
        List<ItemStack> drops = Block.getDrops(harvested, level, pos, null, villager, ItemStack.EMPTY);
        if (!canFitAll(inventory, villager.getVillagerData().getLevel(), drops)) return;
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        drops.forEach(drop -> insert(inventory, villager.getVillagerData().getLevel(), drop));
        level.levelEvent(2001, pos, Block.getId(harvested));
        level.playSound(null, pos, SoundEvents.CROP_BREAK, SoundSource.BLOCKS, 0.8F, 1.0F);
    }

    private static void plant(ServerLevel level, Villager villager, McVillagerWorkInventory inventory, Target target) {
        takeOne(inventory, target.crop().seed(), villager.getVillagerData().getLevel());
        level.setBlockAndUpdate(target.position(), target.crop().block().defaultBlockState());
        level.sendParticles(ParticleTypes.COMPOSTER, target.position().getX() + 0.5D, target.position().getY() + 0.2D,
                target.position().getZ() + 0.5D, 4, 0.18D, 0.08D, 0.18D, 0.01D);
        level.playSound(null, target.position(), SoundEvents.GRASS_PLACE, SoundSource.BLOCKS, 0.65F, 1.0F);
    }

    private static void till(ServerLevel level, Villager villager, McVillagerWorkInventory inventory, BlockPos pos) {
        ItemStack hoe = firstHoe(inventory, villager.getVillagerData().getLevel());
        if (hoe.isEmpty()) {
            McFarmerDiagnostics.trace(villager, "вспашка отменена: допустимая мотыга больше недоступна");
            return;
        }
        BlockState current = level.getBlockState(pos);
        level.setBlockAndUpdate(pos, current.is(Blocks.COARSE_DIRT) ? Blocks.DIRT.defaultBlockState() : Blocks.FARMLAND.defaultBlockState());
        hoe.hurtAndBreak(1, villager, entity -> entity.broadcastBreakEvent(EquipmentSlot.MAINHAND));
        level.levelEvent(2001, pos, Block.getId(current));
        level.playSound(null, pos, SoundEvents.HOE_TILL, SoundSource.BLOCKS, 0.9F, 1.0F);
    }

    private static Optional<Crop> preferredCrop(Villager villager, McVillagerWorkInventory inventory) {
        McFarmerCrop selected = inventory.farmerCrop().orElseGet(() -> {
            EnumMap<McFarmerCropChoice.Kind, Integer> amounts = new EnumMap<>(McFarmerCropChoice.Kind.class);
            for (McFarmerCrop candidate : McFarmerCrop.ordered()) amounts.put(McFarmerCropChoice.Kind.valueOf(candidate.name()), count(inventory, candidate.seed(), villager.getVillagerData().getLevel()));
            McFarmerCrop result = McFarmerCrop.fromChoice(McFarmerCropChoice.choose(amounts, villager.getRandom().nextInt(McFarmerCrop.ordered().size())));
            inventory.setFarmerCrop(result);
            return result;
        });
        return Optional.of(new Crop(selected.seed(), selected.produce(), selected.block()));
    }

    private static boolean hasHoe(McVillagerWorkInventory inventory, int villagerLevel) { return !firstHoe(inventory, villagerLevel).isEmpty(); }
    private static ItemStack firstHoe(McVillagerWorkInventory inventory, int villagerLevel) {
        ItemStack best = inventory.farmerTool();
        int bestTier = McFarmerToolProgression.isUsableHoe(villagerLevel, best)
                ? McFarmerToolProgression.selectionPriority(BuiltInRegistries.ITEM.getKey(best.getItem())) : 0;
        if (bestTier == 0) best = ItemStack.EMPTY;
        for (int slot = 0; slot < inventory.accessibleSlots(villagerLevel); slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (!McFarmerToolProgression.isUsableHoe(villagerLevel, stack)) continue;
            int tier = McFarmerToolProgression.selectionPriority(BuiltInRegistries.ITEM.getKey(stack.getItem()));
            if (tier <= bestTier) continue;
            best = stack;
            bestTier = tier;
        }
        return best;
    }
    private static int count(McVillagerWorkInventory inventory, Item item, int villagerLevel) { int total = 0; for (int slot = 0; slot < inventory.accessibleSlots(villagerLevel); slot++) { ItemStack stack = inventory.getStackInSlot(slot); if (stack.is(item)) total += stack.getCount(); } return total; }
    private static void takeOne(McVillagerWorkInventory inventory, Item item, int villagerLevel) { for (int slot = 0; slot < inventory.accessibleSlots(villagerLevel); slot++) if (inventory.getStackInSlot(slot).is(item)) { inventory.extractItem(slot, 1, false); return; } }
    private static boolean canFitAll(McVillagerWorkInventory inventory, int villagerLevel, List<ItemStack> drops) { McVillagerWorkInventory copy = new McVillagerWorkInventory(); for (int slot = 0; slot < inventory.getSlots(); slot++) copy.setStackInSlot(slot, inventory.getStackInSlot(slot).copy()); for (ItemStack drop : drops) if (!insert(copy, villagerLevel, drop.copy()).isEmpty()) return false; return true; }
    private static ItemStack insert(McVillagerWorkInventory inventory, int villagerLevel, ItemStack stack) { ItemStack remaining = stack; for (int slot = 0; slot < inventory.accessibleSlots(villagerLevel) && !remaining.isEmpty(); slot++) remaining = inventory.insertItem(slot, remaining, false); return remaining; }

    private static McFarmerWorkState stateFor(Target target, long completesAt) {
        return new McFarmerWorkState(target.action(), target.position(), completesAt, McFarmerCrop.fromSeed(target.crop().seed()).orElseThrow().id());
    }
    private static Target targetFromState(McFarmerWorkState state) {
        if (state == null) return null;
        return McFarmerCrop.fromId(state.cropId()).map(crop -> new Target(state.action(), state.target(), new Crop(crop.seed(), crop.produce(), crop.block()))).orElse(null);
    }
    private record Crop(Item seed, Item produce, Block block) {}
    private record Target(McFarmerFieldAction action, BlockPos position, Crop crop) {}
}
