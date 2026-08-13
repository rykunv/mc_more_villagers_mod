package com.rykunv.mc_more_villagers_mod;

import net.minecraft.core.BlockPos;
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

import java.util.List;
import java.util.Optional;

/** Small server-side worker that tends only the farmer's explicitly assigned field. */
public final class McFarmerFieldWork {
    private static final double ACTION_DISTANCE_SQUARED = 6.25D;

    private McFarmerFieldWork() {}

    public static void tick(Villager villager, McVillagerWorkInventory inventory) {
        if (!(villager.level() instanceof ServerLevel level)
                || villager.getVillagerData().getProfession() != net.minecraft.world.entity.npc.VillagerProfession.FARMER
                || !level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)
                || villager.isSleeping() || villager.getTradingPlayer() != null
                || !villager.getBrain().isActive(net.minecraft.world.entity.schedule.Activity.WORK)) return;
        Optional<McFarmerField> field = inventory.farmerField();
        if (field.isEmpty() || villager.tickCount % 20 != 0) return;
        Crop crop = preferredCrop(inventory).orElse(null);
        if (crop == null) return;
        Target target = findTarget(level, field.orElseThrow(), crop, inventory).orElse(null);
        if (target == null) return;
        if (villager.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(target.position())) > ACTION_DISTANCE_SQUARED) {
            villager.getNavigation().moveTo(target.position().getX() + 0.5D, target.position().getY(), target.position().getZ() + 0.5D, 0.55D);
            return;
        }
        perform(level, villager, inventory, crop, target);
    }

    private static Optional<Target> findTarget(ServerLevel level, McFarmerField field, Crop crop, McVillagerWorkInventory inventory) {
        for (McFarmerFieldAction action : List.of(McFarmerFieldAction.HARVEST, McFarmerFieldAction.PLANT, McFarmerFieldAction.TILL)) {
            for (int x = field.minX(); x <= field.maxX(); x++) for (int z = field.minZ(); z <= field.maxZ(); z++) {
                BlockPos ground = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1, z);
                Target candidate = targetAt(level, ground, crop, action, inventory);
                if (candidate != null) return Optional.of(candidate);
            }
        }
        return Optional.empty();
    }

    private static Target targetAt(ServerLevel level, BlockPos ground, Crop crop, McFarmerFieldAction action, McVillagerWorkInventory inventory) {
        BlockState state = level.getBlockState(ground);
        if (action == McFarmerFieldAction.HARVEST && state.is(crop.block()) && state.getBlock() instanceof CropBlock cropBlock
                && cropBlock.isMaxAge(state) && count(inventory, crop.seed()) > 0) {
            List<ItemStack> drops = Block.getDrops(state, level, ground, null);
            return canFitAll(inventory, drops) ? new Target(action, ground) : null;
        }
        if (action == McFarmerFieldAction.PLANT && state.is(Blocks.FARMLAND) && level.getBlockState(ground.above()).isAir()
                && count(inventory, crop.seed()) > 0) return new Target(action, ground.above());
        if (action == McFarmerFieldAction.TILL && hasHoe(inventory) && level.getBlockState(ground.above()).isAir()
                && (state.is(Blocks.DIRT) || state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.DIRT_PATH) || state.is(Blocks.COARSE_DIRT))) return new Target(action, ground);
        return null;
    }

    private static void perform(ServerLevel level, Villager villager, McVillagerWorkInventory inventory, Crop crop, Target target) {
        switch (target.action()) {
            case HARVEST -> harvest(level, villager, inventory, target.position());
            case PLANT -> { takeOne(inventory, crop.seed()); level.setBlockAndUpdate(target.position(), crop.block().defaultBlockState()); }
            case TILL -> till(level, villager, inventory, target.position());
            case NONE -> { }
        }
    }

    private static void harvest(ServerLevel level, Villager villager, McVillagerWorkInventory inventory, BlockPos pos) {
        List<ItemStack> drops = Block.getDrops(level.getBlockState(pos), level, pos, null, villager, ItemStack.EMPTY);
        if (!canFitAll(inventory, drops)) return;
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        drops.forEach(drop -> insert(inventory, drop));
    }

    private static void till(ServerLevel level, Villager villager, McVillagerWorkInventory inventory, BlockPos pos) {
        ItemStack hoe = firstHoe(inventory);
        if (hoe.isEmpty()) return;
        BlockState current = level.getBlockState(pos);
        level.setBlockAndUpdate(pos, current.is(Blocks.COARSE_DIRT) ? Blocks.DIRT.defaultBlockState() : Blocks.FARMLAND.defaultBlockState());
        hoe.hurtAndBreak(1, villager, entity -> entity.broadcastBreakEvent(EquipmentSlot.MAINHAND));
    }

    private static Optional<Crop> preferredCrop(McVillagerWorkInventory inventory) {
        return List.of(new Crop(Items.WHEAT_SEEDS, Blocks.WHEAT), new Crop(Items.CARROT, Blocks.CARROTS),
                        new Crop(Items.POTATO, Blocks.POTATOES), new Crop(Items.BEETROOT_SEEDS, Blocks.BEETROOTS))
                .stream().filter(crop -> count(inventory, crop.seed()) > 0)
                .max(java.util.Comparator.comparingInt(crop -> count(inventory, crop.seed())));
    }

    private static boolean hasHoe(McVillagerWorkInventory inventory) { return !firstHoe(inventory).isEmpty(); }
    private static ItemStack firstHoe(McVillagerWorkInventory inventory) {
        for (int slot = 0; slot < inventory.getSlots(); slot++) { ItemStack stack = inventory.getStackInSlot(slot); if (stack.getItem() instanceof HoeItem && stack.getDamageValue() < stack.getMaxDamage()) return stack; }
        return ItemStack.EMPTY;
    }
    private static int count(McVillagerWorkInventory inventory, Item item) { int total = 0; for (int slot = 0; slot < inventory.getSlots(); slot++) { ItemStack stack = inventory.getStackInSlot(slot); if (stack.is(item)) total += stack.getCount(); } return total; }
    private static void takeOne(McVillagerWorkInventory inventory, Item item) { for (int slot = 0; slot < inventory.getSlots(); slot++) if (inventory.getStackInSlot(slot).is(item)) { inventory.extractItem(slot, 1, false); return; } }
    private static boolean canFitAll(McVillagerWorkInventory inventory, List<ItemStack> drops) { McVillagerWorkInventory copy = new McVillagerWorkInventory(); for (int slot = 0; slot < inventory.getSlots(); slot++) copy.setStackInSlot(slot, inventory.getStackInSlot(slot).copy()); for (ItemStack drop : drops) if (!insert(copy, drop.copy()).isEmpty()) return false; return true; }
    private static ItemStack insert(McVillagerWorkInventory inventory, ItemStack stack) { ItemStack remaining = stack; for (int slot = 0; slot < inventory.getSlots() && !remaining.isEmpty(); slot++) remaining = inventory.insertItem(slot, remaining, false); return remaining; }

    private record Crop(Item seed, Block block) {}
    private record Target(McFarmerFieldAction action, BlockPos position) {}
}
