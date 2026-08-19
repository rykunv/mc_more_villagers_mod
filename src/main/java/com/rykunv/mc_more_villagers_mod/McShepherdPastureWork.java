package com.rykunv.mc_more_villagers_mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;

import java.util.Comparator;
import java.util.List;

/** Server worker for an assigned shepherd pasture with visible, level-based animal interactions. */
public final class McShepherdPastureWork {
    private static final double ACTION_DISTANCE_SQR = 6.25D;

    private McShepherdPastureWork() {
    }

    public static void tick(Villager villager, McVillagerWorkInventory inventory) {
        if (!(villager.level() instanceof ServerLevel level)
                || villager.getVillagerData().getProfession() != net.minecraft.world.entity.npc.VillagerProfession.SHEPHERD) {
            inventory.clearShepherdWorkState();
            return;
        }
        String workBlocker = workBlocker(villager, level);
        if (workBlocker != null) {
            inventory.clearShepherdWorkState();
            tracePeriodically(villager, "пастух не работает: " + workBlocker);
            return;
        }
        McShepherdPasture pasture = inventory.shepherdPasture().orElse(null);
        if (pasture == null) {
            inventory.clearShepherdWorkState();
            tracePeriodically(villager, "пастух не работает: пастбище не назначено");
            return;
        }
        if (!pastureChunksLoaded(level, pasture)) {
            inventory.clearShepherdWorkState();
            tracePeriodically(villager, "пастух не работает: часть пастбища не загружена");
            return;
        }

        McShepherdWorkState current = inventory.shepherdWorkState().orElse(null);
        if (current != null) {
            advanceCurrentWork(level, villager, inventory, pasture, current);
            return;
        }
        if (villager.tickCount % 20 != 0) return;
        chooseNewWork(level, villager, inventory, pasture);
    }

    public static ItemStack activeItem(Villager villager, McVillagerWorkInventory inventory) {
        McShepherdWorkState state = inventory.shepherdWorkState().orElse(null);
        if (state == null) return ItemStack.EMPTY;
        Item item = state.phase().isShearing() ? Items.SHEARS : Items.WHEAT;
        ItemStack stack = first(inventory, villager.getVillagerData().getLevel(), item);
        return stack.isEmpty() ? ItemStack.EMPTY : stack.copyWithCount(1);
    }

    private static void chooseNewWork(ServerLevel level, Villager villager, McVillagerWorkInventory inventory, McShepherdPasture pasture) {
        List<Sheep> sheep = sheepInPasture(level, pasture);
        ItemStack shears = first(inventory, villager.getVillagerData().getLevel(), Items.SHEARS);
        tracePeriodically(villager, "проверка пастбища: овец=" + sheep.size() + ", вместимость=" + capacity(level, pasture)
                + ", ножницы=" + !shears.isEmpty() + ", пшеница=" + first(inventory, villager.getVillagerData().getLevel(), Items.WHEAT).getCount());
        Sheep shearTarget = sheep.stream().filter(McShepherdPastureWork::isShearable)
                .min(Comparator.comparingDouble(villager::distanceToSqr)).orElse(null);
        if (shearTarget != null && !shears.isEmpty() && canFit(inventory, villager.getVillagerData().getLevel(), 3)) {
            inventory.setShepherdWorkState(new McShepherdWorkState(McShepherdWorkState.Phase.SHEAR_WALK,
                    shearTarget.getUUID(), null, 0L));
            McFarmerDiagnostics.trace(villager, "пастух выбрал овцу для стрижки");
            return;
        }

        if (sheep.size() >= capacity(level, pasture)) return;
        ItemStack wheat = first(inventory, villager.getVillagerData().getLevel(), Items.WHEAT);
        List<Sheep> pair = sheep.stream().filter(McShepherdPastureWork::canBreed).limit(2).toList();
        if (pair.size() == 2 && wheat.getCount() >= 2) {
            inventory.setShepherdWorkState(new McShepherdWorkState(McShepherdWorkState.Phase.BREED_FIRST_WALK,
                    pair.get(0).getUUID(), pair.get(1).getUUID(), 0L));
            McFarmerDiagnostics.trace(villager, "пастух выбрал пару овец для разведения");
        }
    }

    private static void advanceCurrentWork(ServerLevel level, Villager villager, McVillagerWorkInventory inventory,
                                           McShepherdPasture pasture, McShepherdWorkState state) {
        Sheep first = sheep(level, state.firstSheep());
        Sheep second = state.secondSheep() == null ? null : sheep(level, state.secondSheep());
        switch (state.phase()) {
            case SHEAR_WALK -> walkOrWait(level, villager, inventory, state, first, pasture, true);
            case SHEAR_WAIT -> finishShearing(level, villager, inventory, pasture, state, first);
            case BREED_FIRST_WALK -> walkOrWait(level, villager, inventory, state, first, pasture, false);
            case BREED_FIRST_WAIT -> finishFirstFeed(level, villager, inventory, pasture, state, first, second);
            case BREED_SECOND_WALK -> walkOrWait(level, villager, inventory, state, second, pasture, false);
            case BREED_SECOND_WAIT -> finishSecondFeed(level, villager, inventory, pasture, state, first, second);
        }
    }

    private static void walkOrWait(ServerLevel level, Villager villager, McVillagerWorkInventory inventory,
                                   McShepherdWorkState state, Sheep target, McShepherdPasture pasture, boolean shearing) {
        if (target == null || !pasture.containsAnimalFeet(target.blockPosition()) || (shearing ? !isShearable(target) : !canBreed(target))) {
            cancel(villager, inventory, "цель больше не подходит");
            return;
        }
        if (villager.distanceToSqr(target) > ACTION_DISTANCE_SQR) {
            if (!villager.getNavigation().isInProgress()) villager.getNavigation().moveTo(target, .55D);
            return;
        }
        int delay = shearing ? McShepherdActionTiming.shearTicks(villager.getVillagerData().getLevel())
                : McShepherdActionTiming.feedTicks(villager.getVillagerData().getLevel());
        McShepherdWorkState.Phase waiting = switch (state.phase()) {
            case SHEAR_WALK -> McShepherdWorkState.Phase.SHEAR_WAIT;
            case BREED_FIRST_WALK -> McShepherdWorkState.Phase.BREED_FIRST_WAIT;
            case BREED_SECOND_WALK -> McShepherdWorkState.Phase.BREED_SECOND_WAIT;
            default -> throw new IllegalStateException("Ожидание можно начать только после подхода");
        };
        villager.getNavigation().stop();
        inventory.setShepherdWorkState(new McShepherdWorkState(waiting, state.firstSheep(), state.secondSheep(), level.getGameTime() + delay));
        McFarmerDiagnostics.trace(villager, "пастух начал подготовку: " + delay + " тиков");
    }

    private static void finishShearing(ServerLevel level, Villager villager, McVillagerWorkInventory inventory,
                                       McShepherdPasture pasture, McShepherdWorkState state, Sheep sheep) {
        if (level.getGameTime() < state.completesAtGameTime()) return;
        ItemStack shears = first(inventory, villager.getVillagerData().getLevel(), Items.SHEARS);
        if (sheep == null || !pasture.containsAnimalFeet(sheep.blockPosition()) || !isShearable(sheep) || shears.isEmpty()
                || !canFit(inventory, villager.getVillagerData().getLevel(), 3)) {
            cancel(villager, inventory, "стрижка отменена перед завершением");
            return;
        }
        sheep.setSheared(true);
        sheep.playSound(SoundEvents.SHEEP_SHEAR, 1F, 1F);
        int wool = 1 + villager.getRandom().nextInt(3);
        ItemStack stack = new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(
                net.minecraft.resources.ResourceLocation.withDefaultNamespace(sheep.getColor().getName() + "_wool")), wool);
        insert(inventory, villager.getVillagerData().getLevel(), stack);
        shears.hurtAndBreak(1, villager, ignored -> {
        });
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, sheep.getX(), sheep.getY() + .6D, sheep.getZ(), 4, .25D, .25D, .25D, .01D);
        inventory.clearShepherdWorkState();
        McFarmerDiagnostics.trace(villager, "пастух постриг овцу после подготовки: " + wool + " шерсти");
    }

    private static void finishFirstFeed(ServerLevel level, Villager villager, McVillagerWorkInventory inventory,
                                        McShepherdPasture pasture, McShepherdWorkState state, Sheep first, Sheep second) {
        if (level.getGameTime() < state.completesAtGameTime()) return;
        ItemStack wheat = first(inventory, villager.getVillagerData().getLevel(), Items.WHEAT);
        if (!canFeedFirst(first, second, pasture) || wheat.getCount() < 2) {
            cancel(villager, inventory, "первая овца для разведения больше не подходит");
            return;
        }
        first.setInLoveTime(600);
        wheat.shrink(1);
        inventory.setShepherdWorkState(new McShepherdWorkState(McShepherdWorkState.Phase.BREED_SECOND_WALK,
                state.firstSheep(), state.secondSheep(), 0L));
        McFarmerDiagnostics.trace(villager, "пастух накормил первую овцу");
    }

    private static void finishSecondFeed(ServerLevel level, Villager villager, McVillagerWorkInventory inventory,
                                         McShepherdPasture pasture, McShepherdWorkState state, Sheep first, Sheep second) {
        if (level.getGameTime() < state.completesAtGameTime()) return;
        ItemStack wheat = first(inventory, villager.getVillagerData().getLevel(), Items.WHEAT);
        if (!isAdultInside(first, pasture) || !canBreed(second) || !pasture.containsAnimalFeet(second.blockPosition()) || wheat.isEmpty()) {
            cancel(villager, inventory, "вторая овца для разведения больше не подходит");
            return;
        }
        second.setInLoveTime(600);
        wheat.shrink(1);
        inventory.clearShepherdWorkState();
        McFarmerDiagnostics.trace(villager, "пастух накормил вторую овцу");
    }

    private static boolean canFeedFirst(Sheep first, Sheep second, McShepherdPasture pasture) {
        return canBreed(first) && canBreed(second) && pasture.containsAnimalFeet(first.blockPosition()) && pasture.containsAnimalFeet(second.blockPosition());
    }

    private static void cancel(Villager villager, McVillagerWorkInventory inventory, String reason) {
        villager.getNavigation().stop();
        inventory.clearShepherdWorkState();
        McFarmerDiagnostics.trace(villager, "пастух отменил задачу: " + reason);
    }

    private static Sheep sheep(ServerLevel level, java.util.UUID uuid) {
        Entity entity = level.getEntity(uuid);
        return entity instanceof Sheep sheep ? sheep : null;
    }

    private static boolean isShearable(Sheep sheep) {
        return sheep.isAlive() && !sheep.isBaby() && !sheep.isSheared();
    }

    private static boolean canBreed(Sheep sheep) {
        return isAdultInside(sheep, null) && sheep.canFallInLove();
    }

    private static boolean isAdultInside(Sheep sheep, McShepherdPasture pasture) {
        return sheep != null && sheep.isAlive() && !sheep.isBaby() && (pasture == null || pasture.containsAnimalFeet(sheep.blockPosition()));
    }

    private static String workBlocker(Villager villager, ServerLevel level) {
        if (!level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return "mobGriefing выключен";
        if (villager.isSleeping()) return "житель спит";
        if (villager.getTradingPlayer() != null) return "идёт торговля";
        if (villager.getBrain().isActive(net.minecraft.world.entity.schedule.Activity.PANIC)) return "житель в панике";
        if (!villager.getBrain().isActive(net.minecraft.world.entity.schedule.Activity.WORK)) return "сейчас не рабочее время";
        return null;
    }

    private static boolean canWork(Villager villager, ServerLevel level) {
        return villager.getVillagerData().getProfession() == net.minecraft.world.entity.npc.VillagerProfession.SHEPHERD
                && workBlocker(villager, level) == null;
    }

    private static void tracePeriodically(Villager villager, String message) {
        if (villager.tickCount % 100 == 0) McFarmerDiagnostics.trace(villager, message);
    }

    private static List<Sheep> sheepInPasture(ServerLevel level, McShepherdPasture pasture) {
        return level.getEntitiesOfClass(Sheep.class, pasture.animalSearchBounds(), candidate -> candidate.isAlive() && pasture.containsAnimalFeet(candidate.blockPosition()));
    }

    private static boolean pastureChunksLoaded(ServerLevel level, McShepherdPasture pasture) {
        return level.hasChunkAt(new BlockPos(pasture.minX(), pasture.minY(), pasture.minZ()))
                && level.hasChunkAt(new BlockPos(pasture.maxX(), pasture.maxY(), pasture.maxZ()));
    }

    private static int capacity(ServerLevel level, McShepherdPasture pasture) {
        int n = 0;
        for (int x = pasture.minX(); x <= pasture.maxX(); x++) for (int y = pasture.minY(); y <= pasture.maxY(); y++) for (int z = pasture.minZ(); z <= pasture.maxZ(); z++) {
            BlockPos p = new BlockPos(x, y, z);
            if (McShepherdPastureBlockEligibility.isEligible(level.getBlockState(p), level.getBlockState(p.above()).isAir(), level.getBlockState(p.above(2)).isAir())) n++;
        }
        return McShepherdPasture.capacityForEligibleBlocks(n);
    }

    private static ItemStack first(McVillagerWorkInventory inventory, int level, Item item) {
        for (int i = 0; i < inventory.accessibleSlots(level); i++) if (inventory.getStackInSlot(i).is(item)) return inventory.getStackInSlot(i);
        return ItemStack.EMPTY;
    }

    private static boolean canFit(McVillagerWorkInventory inventory, int level, int count) {
        ItemStack remaining = new ItemStack(Items.WHITE_WOOL, count);
        for (int i = 0; i < inventory.accessibleSlots(level) && !remaining.isEmpty(); i++) remaining = inventory.insertItem(i, remaining, true);
        return remaining.isEmpty();
    }

    private static void insert(McVillagerWorkInventory inventory, int level, ItemStack stack) {
        for (int i = 0; i < inventory.accessibleSlots(level) && !stack.isEmpty(); i++) stack = inventory.insertItem(i, stack, false);
    }
}
