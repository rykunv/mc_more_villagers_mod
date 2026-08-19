package com.rykunv.mc_more_villagers_mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.phys.AABB;
import java.util.Comparator;
import java.util.List;

/** Conservative server worker for an explicitly assigned shepherd pasture. */
public final class McShepherdPastureWork {
    private static final double ACTION_DISTANCE_SQR = 6.25D;
    private McShepherdPastureWork() {}

    public static void tick(Villager villager, McVillagerWorkInventory inventory) {
        if (!(villager.level() instanceof ServerLevel level) || !canWork(villager, level) || villager.tickCount % 20 != 0) return;
        McShepherdPasture pasture = inventory.shepherdPasture().orElse(null); if (pasture == null) return;
        if (!level.hasChunkAt(new BlockPos(pasture.minX(), pasture.minY(), pasture.minZ())) || !level.hasChunkAt(new BlockPos(pasture.maxX(), pasture.maxY(), pasture.maxZ()))) return;
        List<Sheep> sheep = level.getEntitiesOfClass(Sheep.class, pasture.outlineBounds(), candidate -> candidate.isAlive());
        Sheep shearTarget = sheep.stream().filter(s -> !s.isBaby() && !s.isSheared()).min(Comparator.comparingDouble(villager::distanceToSqr)).orElse(null);
        ItemStack shears = first(inventory, villager.getVillagerData().getLevel(), Items.SHEARS);
        if (shearTarget != null && !shears.isEmpty() && canFit(inventory, villager.getVillagerData().getLevel(), 3)) { approachOrShear(level, villager, inventory, shearTarget, shears); return; }
        int capacity = capacity(level, pasture);
        if (sheep.size() >= capacity) return;
        List<Sheep> pair = sheep.stream().filter(s -> !s.isBaby() && s.canFallInLove()).limit(2).toList();
        ItemStack wheat = first(inventory, villager.getVillagerData().getLevel(), Items.WHEAT);
        if (pair.size() == 2 && wheat.getCount() >= 2) breedOrApproach(villager, inventory, pair, wheat);
    }

    public static ItemStack activeItem(Villager villager, McVillagerWorkInventory inventory) {
        if (!(villager.level() instanceof ServerLevel level) || !canWork(villager, level) || inventory.shepherdPasture().isEmpty()) return ItemStack.EMPTY;
        McShepherdPasture pasture = inventory.shepherdPasture().orElseThrow();
        boolean shearable = !level.getEntitiesOfClass(Sheep.class, pasture.outlineBounds(), s -> !s.isBaby() && !s.isSheared()).isEmpty();
        ItemStack item = first(inventory, villager.getVillagerData().getLevel(), shearable ? Items.SHEARS : Items.WHEAT);
        return item.isEmpty() ? ItemStack.EMPTY : item.copyWithCount(1);
    }

    private static void approachOrShear(ServerLevel level, Villager villager, McVillagerWorkInventory inventory, Sheep sheep, ItemStack shears) {
        if (villager.distanceToSqr(sheep) > ACTION_DISTANCE_SQR) { McFarmerDiagnostics.trace(villager, "пастух идёт стричь овцу"); villager.getNavigation().moveTo(sheep, .55D); return; }
        sheep.setSheared(true); sheep.playSound(SoundEvents.SHEEP_SHEAR, 1F, 1F);
        int wool = 1 + villager.getRandom().nextInt(3); ItemStack stack = new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.withDefaultNamespace(sheep.getColor().getName() + "_wool")), wool);
        insert(inventory, villager.getVillagerData().getLevel(), stack); shears.hurtAndBreak(1, villager, ignored -> {});
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, sheep.getX(), sheep.getY() + .6D, sheep.getZ(), 4, .25D, .25D, .25D, .01D);
        McFarmerDiagnostics.trace(villager, "пастух постриг овцу: " + wool + " шерсти");
    }
    private static void breedOrApproach(Villager villager, McVillagerWorkInventory inventory, List<Sheep> pair, ItemStack wheat) {
        Sheep first = pair.get(0), second = pair.get(1);
        if (villager.distanceToSqr(first) > ACTION_DISTANCE_SQR) { McFarmerDiagnostics.trace(villager, "пастух идёт к первой овце для разведения"); villager.getNavigation().moveTo(first, .55D); return; }
        if (villager.distanceToSqr(second) > ACTION_DISTANCE_SQR) { McFarmerDiagnostics.trace(villager, "пастух идёт ко второй овце для разведения"); villager.getNavigation().moveTo(second, .55D); return; }
        first.setInLoveTime(600); second.setInLoveTime(600); wheat.shrink(2);
        McFarmerDiagnostics.trace(villager, "пастух накормил пару овец пшеницей");
    }
    private static boolean canWork(Villager villager, ServerLevel level) { return villager.getVillagerData().getProfession() == net.minecraft.world.entity.npc.VillagerProfession.SHEPHERD && level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING) && !villager.isSleeping() && villager.getTradingPlayer() == null && villager.getBrain().isActive(net.minecraft.world.entity.schedule.Activity.WORK) && !villager.getBrain().isActive(net.minecraft.world.entity.schedule.Activity.PANIC); }
    private static int capacity(ServerLevel level, McShepherdPasture pasture) { int n=0; for(int x=pasture.minX();x<=pasture.maxX();x++) for(int y=pasture.minY();y<=pasture.maxY();y++) for(int z=pasture.minZ();z<=pasture.maxZ();z++) { BlockPos p=new BlockPos(x,y,z); if(McShepherdPastureBlockEligibility.isEligible(level.getBlockState(p), level.getBlockState(p.above()).isAir(), level.getBlockState(p.above(2)).isAir())) n++; } return McShepherdPasture.capacityForEligibleBlocks(n); }
    private static ItemStack first(McVillagerWorkInventory inventory,int level,net.minecraft.world.item.Item item){for(int i=0;i<inventory.accessibleSlots(level);i++)if(inventory.getStackInSlot(i).is(item))return inventory.getStackInSlot(i);return ItemStack.EMPTY;}
    private static boolean canFit(McVillagerWorkInventory inventory,int level,int count){ItemStack r=new ItemStack(Items.WHITE_WOOL,count);for(int i=0;i<inventory.accessibleSlots(level)&&!r.isEmpty();i++)r=inventory.insertItem(i,r,true);return r.isEmpty();}
    private static void insert(McVillagerWorkInventory inventory,int level,ItemStack stack){for(int i=0;i<inventory.accessibleSlots(level)&&!stack.isEmpty();i++)stack=inventory.insertItem(i,stack,false);}
}
