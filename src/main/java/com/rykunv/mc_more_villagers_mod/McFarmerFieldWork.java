package com.rykunv.mc_more_villagers_mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.EnumMap;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Small server-side worker that tends only the farmer's explicitly assigned field. */
public final class McFarmerFieldWork {
    private static final double ACTION_DISTANCE_SQUARED = 6.25D;
    private static final Map<java.util.UUID, PendingAction> PENDING = new HashMap<>();

    private McFarmerFieldWork() {}

    public static ItemStack activeItem(Villager villager, McVillagerWorkInventory inventory) {
        if (villager.getVillagerData().getProfession() != net.minecraft.world.entity.npc.VillagerProfession.FARMER
                || !villager.getBrain().isActive(net.minecraft.world.entity.schedule.Activity.WORK)
                || villager.isSleeping() || villager.getTradingPlayer() != null
                || !(villager.level() instanceof ServerLevel level)
                || !level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return ItemStack.EMPTY;
        PendingAction pending = PENDING.get(villager.getUUID());
        Crop crop = inventory.farmerCrop().map(selected -> new Crop(selected.seed(), selected.produce(), selected.block())).orElse(null);
        if (pending != null && crop != null) {
            if (pending.target().action() == McFarmerFieldAction.PLANT) return new ItemStack(crop.seed());
            if (pending.target().action() == McFarmerFieldAction.HARVEST) return new ItemStack(crop.produce());
        }
        ItemStack hoe = firstHoe(inventory, villager.getVillagerData().getLevel());
        return hoe.isEmpty() ? ItemStack.EMPTY : hoe.copyWithCount(1);
    }

    public static void tick(Villager villager, McVillagerWorkInventory inventory) {
        if (!(villager.level() instanceof ServerLevel level)
                || villager.getVillagerData().getProfession() != net.minecraft.world.entity.npc.VillagerProfession.FARMER
                || !level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)
                || villager.isSleeping() || villager.getTradingPlayer() != null
                || !villager.getBrain().isActive(net.minecraft.world.entity.schedule.Activity.WORK)) {
            PENDING.remove(villager.getUUID());
            return;
        }
        Optional<McFarmerField> field = inventory.farmerField();
        if (field.isEmpty()) return;
        Crop crop = preferredCrop(villager, inventory).orElse(null);
        if (crop == null) return;
        PendingAction pending = PENDING.get(villager.getUUID());
        if (pending != null) {
            if (!isStillValid(level, pending.target(), crop, inventory, villager.getVillagerData().getLevel())) { PENDING.remove(villager.getUUID()); return; }
            if (villager.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(pending.target().position())) > ACTION_DISTANCE_SQUARED) {
                villager.getNavigation().moveTo(pending.target().position().getX() + 0.5D, pending.target().position().getY(), pending.target().position().getZ() + 0.5D, 0.55D);
                return;
            }
            if (pending.completesAt() == 0L) {
                PENDING.put(villager.getUUID(), new PendingAction(pending.target(), level.getGameTime() + delayFor(inventory, villager.getVillagerData().getLevel(), pending.target().action())));
                return;
            }
            if (level.getGameTime() >= pending.completesAt()) { perform(level, villager, inventory, crop, pending.target()); PENDING.remove(villager.getUUID()); }
            return;
        }
        if (villager.tickCount % 20 != 0) return;
        Target target = findTarget(level, field.orElseThrow(), crop, inventory, villager.getVillagerData().getLevel()).orElse(null);
        if (target == null) return;
        PENDING.put(villager.getUUID(), new PendingAction(target, 0L));
    }

    private static Optional<Target> findTarget(ServerLevel level, McFarmerField field, Crop crop, McVillagerWorkInventory inventory, int villagerLevel) {
        McFarmerCrop retiring = inventory.retiringFarmerCrop().orElse(null);
        if (retiring != null) {
            Crop retiringCrop = new Crop(retiring.seed(), retiring.produce(), retiring.block());
            boolean oldPlantsRemain = false;
            for (int x = field.minX(); x <= field.maxX(); x++) for (int z = field.minZ(); z <= field.maxZ(); z++) {
                BlockPos ground = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1, z);
                BlockState state = level.getBlockState(ground);
                if (state.is(retiringCrop.block())) {
                    oldPlantsRemain = true;
                    Target candidate = harvestTarget(level, ground, retiringCrop, inventory, villagerLevel, false);
                    if (candidate != null) return Optional.of(candidate);
                }
            }
            if (!oldPlantsRemain) inventory.clearRetiringFarmerCrop();
            else return Optional.empty();
        }
        for (McFarmerFieldAction action : List.of(McFarmerFieldAction.TILL, McFarmerFieldAction.PLANT, McFarmerFieldAction.HARVEST)) {
            for (int x = field.minX(); x <= field.maxX(); x++) for (int z = field.minZ(); z <= field.maxZ(); z++) {
                BlockPos ground = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1, z);
                Target candidate = targetAt(level, ground, crop, action, inventory, villagerLevel);
                if (candidate != null) return Optional.of(candidate);
            }
        }
        return Optional.empty();
    }

    private static boolean isStillValid(ServerLevel level, Target target, Crop crop, McVillagerWorkInventory inventory, int villagerLevel) {
        if (target.action() == McFarmerFieldAction.HARVEST) {
            BlockState state = level.getBlockState(target.position());
            if (!(state.getBlock() instanceof CropBlock cropBlock) || !cropBlock.isMaxAge(state)) return false;
            return canFitAll(inventory, villagerLevel, Block.getDrops(state, level, target.position(), null));
        }
        return targetAt(level, target.action() == McFarmerFieldAction.PLANT ? target.position().below() : target.position(), crop, target.action(), inventory, villagerLevel) != null;
    }

    private static int delayFor(McVillagerWorkInventory inventory, int villagerLevel, McFarmerFieldAction action) {
        if (action == McFarmerFieldAction.PLANT) return McFarmerHoeWorkTime.PLANT_TICKS;
        if (action == McFarmerFieldAction.HARVEST) return McFarmerHoeWorkTime.HARVEST_TICKS;
        ItemStack hoe = firstHoe(inventory, villagerLevel);
        return hoe.isEmpty() ? McFarmerHoeWorkTime.delayTicks(net.minecraft.resources.ResourceLocation.withDefaultNamespace("wooden_hoe"))
                : McFarmerHoeWorkTime.delayTicks(BuiltInRegistries.ITEM.getKey(hoe.getItem()));
    }

    private static Target targetAt(ServerLevel level, BlockPos ground, Crop crop, McFarmerFieldAction action, McVillagerWorkInventory inventory, int villagerLevel) {
        BlockState state = level.getBlockState(ground);
        if (action == McFarmerFieldAction.HARVEST) return harvestTarget(level, ground, crop, inventory, villagerLevel, true);
        if (action == McFarmerFieldAction.PLANT && state.is(Blocks.FARMLAND) && level.getBlockState(ground.above()).isAir()
                && count(inventory, crop.seed(), villagerLevel) > 0) return new Target(action, ground.above());
        if (action == McFarmerFieldAction.TILL && hasHoe(inventory, villagerLevel) && level.getBlockState(ground.above()).isAir()
                && (state.is(Blocks.DIRT) || state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.DIRT_PATH) || state.is(Blocks.COARSE_DIRT))) return new Target(action, ground);
        return null;
    }

    private static Target harvestTarget(ServerLevel level, BlockPos ground, Crop crop, McVillagerWorkInventory inventory, int villagerLevel, boolean requiresSeed) {
        BlockState state = level.getBlockState(ground);
        if (!state.is(crop.block()) || !(state.getBlock() instanceof CropBlock cropBlock) || !cropBlock.isMaxAge(state)
                || (requiresSeed && count(inventory, crop.seed(), villagerLevel) <= 0)) return null;
        List<ItemStack> drops = Block.getDrops(state, level, ground, null);
        return canFitAll(inventory, villagerLevel, drops) ? new Target(McFarmerFieldAction.HARVEST, ground) : null;
    }

    private static void perform(ServerLevel level, Villager villager, McVillagerWorkInventory inventory, Crop crop, Target target) {
        switch (target.action()) {
            case HARVEST -> harvest(level, villager, inventory, target.position());
            case PLANT -> { takeOne(inventory, crop.seed(), villager.getVillagerData().getLevel()); level.setBlockAndUpdate(target.position(), crop.block().defaultBlockState()); }
            case TILL -> till(level, villager, inventory, target.position());
            case NONE -> { }
        }
    }

    private static void harvest(ServerLevel level, Villager villager, McVillagerWorkInventory inventory, BlockPos pos) {
        List<ItemStack> drops = Block.getDrops(level.getBlockState(pos), level, pos, null, villager, ItemStack.EMPTY);
        if (!canFitAll(inventory, villager.getVillagerData().getLevel(), drops)) return;
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        drops.forEach(drop -> insert(inventory, villager.getVillagerData().getLevel(), drop));
    }

    private static void till(ServerLevel level, Villager villager, McVillagerWorkInventory inventory, BlockPos pos) {
        ItemStack hoe = firstHoe(inventory, villager.getVillagerData().getLevel());
        if (hoe.isEmpty()) return;
        BlockState current = level.getBlockState(pos);
        level.setBlockAndUpdate(pos, current.is(Blocks.COARSE_DIRT) ? Blocks.DIRT.defaultBlockState() : Blocks.FARMLAND.defaultBlockState());
        hoe.hurtAndBreak(1, villager, entity -> entity.broadcastBreakEvent(EquipmentSlot.MAINHAND));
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
        for (int slot = 0; slot < inventory.accessibleSlots(villagerLevel); slot++) { ItemStack stack = inventory.getStackInSlot(slot); if (stack.getItem() instanceof HoeItem && stack.getDamageValue() < stack.getMaxDamage()) return stack; }
        return ItemStack.EMPTY;
    }
    private static int count(McVillagerWorkInventory inventory, Item item, int villagerLevel) { int total = 0; for (int slot = 0; slot < inventory.accessibleSlots(villagerLevel); slot++) { ItemStack stack = inventory.getStackInSlot(slot); if (stack.is(item)) total += stack.getCount(); } return total; }
    private static void takeOne(McVillagerWorkInventory inventory, Item item, int villagerLevel) { for (int slot = 0; slot < inventory.accessibleSlots(villagerLevel); slot++) if (inventory.getStackInSlot(slot).is(item)) { inventory.extractItem(slot, 1, false); return; } }
    private static boolean canFitAll(McVillagerWorkInventory inventory, int villagerLevel, List<ItemStack> drops) { McVillagerWorkInventory copy = new McVillagerWorkInventory(); for (int slot = 0; slot < inventory.getSlots(); slot++) copy.setStackInSlot(slot, inventory.getStackInSlot(slot).copy()); for (ItemStack drop : drops) if (!insert(copy, villagerLevel, drop.copy()).isEmpty()) return false; return true; }
    private static ItemStack insert(McVillagerWorkInventory inventory, int villagerLevel, ItemStack stack) { ItemStack remaining = stack; for (int slot = 0; slot < inventory.accessibleSlots(villagerLevel) && !remaining.isEmpty(); slot++) remaining = inventory.insertItem(slot, remaining, false); return remaining; }

    private record Crop(Item seed, Item produce, Block block) {}
    private record Target(McFarmerFieldAction action, BlockPos position) {}
    private record PendingAction(Target target, long completesAt) {}
}
