package com.rykunv.mc_more_villagers_mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayerFactory;

import java.util.List;

/** Autonomous fishing cycle; catches are calculated by the vanilla fishing loot table. */
public final class McFisherFishingWork {
    private static final double SHORE_DISTANCE_SQR = 9.0D;
    private McFisherFishingWork() {}
    public static void tick(Villager villager, McVillagerWorkInventory inventory) {
        if (!McFisherWorkTickPolicy.shouldRun(net.minecraft.core.registries.BuiltInRegistries.VILLAGER_PROFESSION.getKey(villager.getVillagerData().getProfession()))) return;
        if (!(villager.level() instanceof ServerLevel level)) return;
        String blocker = workBlocker(villager, level);
        if (blocker != null) { cancel(villager, inventory); tracePeriodically(villager, "рыбак не работает: " + blocker); return; }
        McFisherFishingSpot spot = inventory.fisherFishingSpot().orElse(null);
        if (spot == null || !spot.isIn(level.dimension()) || !McFisherOpenWaterValidator.isOpenWater(level, spot.water())) { cancel(villager, inventory); tracePeriodically(villager, "рыбак не работает: место рыбалки не назначено или изменено"); return; }
        McFisherWorkState state = inventory.fisherWorkState().orElse(null);
        if (state == null) { if (villager.tickCount % 20 == 0) start(villager, level, inventory, spot); return; }
        ItemStack rod = firstRod(inventory, villager.getVillagerData().getLevel());
        if (rod.isEmpty()) { cancel(villager, inventory); tracePeriodically(villager, "рыбак не работает: нет исправной удочки"); return; }
        long now = level.getGameTime();
        if (state.phase() == McFisherWorkState.Phase.WALKING) {
            refreshWalkTarget(villager, level, inventory, spot);
            if (inventory.fisherWorkState().isEmpty()) return;
            if (villager.distanceToSqr(Vec3.atCenterOf(spot.water())) > SHORE_DISTANCE_SQR) return;
            villager.getNavigation().stop(); inventory.setFisherWorkState(new McFisherWorkState(McFisherWorkState.Phase.CASTING, now + 10));
            level.playSound(null, villager.blockPosition(), SoundEvents.FISHING_BOBBER_THROW, SoundSource.NEUTRAL, .5F, 1F); return;
        }
        if (now < state.completesAtGameTime()) return;
        if (state.phase() == McFisherWorkState.Phase.COOLDOWN) {
            inventory.clearFisherWorkState();
            return;
        }
        if (state.phase() == McFisherWorkState.Phase.CASTING) {
            inventory.setFisherWorkState(new McFisherWorkState(McFisherWorkState.Phase.WAITING,
                    now + McFisherActionTiming.waitTicks(villager.getVillagerData().getLevel(),
                            EnchantmentHelper.getFishingSpeedBonus(rod), villager.getRandom().nextDouble())));
            splash(level, spot.water(), ParticleTypes.SPLASH, 4); return;
        }
        if (state.phase() == McFisherWorkState.Phase.WAITING) {
            inventory.setFisherWorkState(new McFisherWorkState(McFisherWorkState.Phase.BITING, now + 12));
            level.playSound(null, spot.water(), SoundEvents.FISHING_BOBBER_SPLASH, SoundSource.NEUTRAL, .35F, 1F); splash(level, spot.water(), ParticleTypes.BUBBLE, 10); return;
        }
        List<ItemStack> catches = vanillaCatch(level, spot.water(), rod);
        if (!insertAll(inventory, villager.getVillagerData().getLevel(), catches)) { cancel(villager, inventory); return; }
        rod.hurtAndBreak(1, villager, ignored -> {});
        inventory.setFisherWorkState(new McFisherWorkState(McFisherWorkState.Phase.COOLDOWN,
                now + McFisherActionTiming.cooldownTicks()));
        McFarmerDiagnostics.trace(villager, "рыбак поймал: " + catches.stream().map(stack -> stack.getCount() + " x " + stack.getHoverName().getString()).reduce((a,b) -> a + ", " + b).orElse("ничего"));
    }
    public static ItemStack activeItem(Villager villager, McVillagerWorkInventory inventory) { return inventory.fisherWorkState().filter(state -> state.phase().usesRod()).map(state -> firstRod(inventory, villager.getVillagerData().getLevel()).copyWithCount(1)).orElse(ItemStack.EMPTY); }
    private static void start(Villager villager, ServerLevel level, McVillagerWorkInventory inventory, McFisherFishingSpot spot) {
        if (firstRod(inventory, villager.getVillagerData().getLevel()).isEmpty()) { tracePeriodically(villager, "рыбак не начинает ловлю: нет исправной удочки"); return; }
        if (!hasSpace(inventory, villager.getVillagerData().getLevel())) { tracePeriodically(villager, "рыбак не начинает ловлю: инвентарь заполнен"); return; }
        BlockPos shore = shore(villager, level, spot.water());
        if (shore == null) { tracePeriodically(villager, "рыбак не начинает ловлю: нет достижимого берега рядом с водой"); return; }
        villager.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(shore, .55F, 1)); inventory.setFisherWorkState(new McFisherWorkState(McFisherWorkState.Phase.WALKING, 0));
        McFarmerDiagnostics.trace(villager, "рыбак идёт к месту рыбалки");
    }
    private static BlockPos shore(Villager villager, ServerLevel level, BlockPos water) {
        for (BlockPos shoreBlock : McFisherShoreSearchPolicy.candidates(water)) {
            BlockPos standing = shoreBlock.above();
            if (level.getBlockState(shoreBlock).isAir() || !level.getBlockState(standing).isAir() || !level.getBlockState(standing.above()).isAir()) continue;
            var path = villager.getNavigation().createPath(standing, 0);
            if (path != null && path.canReach()) return standing;
        }
        return null;
    }
    private static void refreshWalkTarget(Villager villager, ServerLevel level, McVillagerWorkInventory inventory, McFisherFishingSpot spot) {
        if (!McFisherRouteRefreshPolicy.shouldRefresh(inventory.fisherWorkState().orElseThrow().phase())) return;
        BlockPos shore = shore(villager, level, spot.water());
        if (shore == null) {
            cancel(villager, inventory);
            McFarmerDiagnostics.trace(villager, "рыбак отменил подход: берег больше недоступен");
            return;
        }
        villager.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(shore, .55F, 1));
    }
    private static List<ItemStack> vanillaCatch(ServerLevel level, BlockPos water, ItemStack rod) {
        FishingHook hook = new FishingHook(FakePlayerFactory.getMinecraft(level), level, EnchantmentHelper.getFishingLuckBonus(rod), EnchantmentHelper.getFishingSpeedBonus(rod));
        hook.setPos(water.getX()+.5D, water.getY()+.1D, water.getZ()+.5D);
        LootParams params = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(water)).withParameter(LootContextParams.TOOL, rod.copy()).withParameter(LootContextParams.THIS_ENTITY, hook).withLuck(EnchantmentHelper.getFishingLuckBonus(rod)).create(LootContextParamSets.FISHING);
        return level.getServer().getLootData().getLootTable(BuiltInLootTables.FISHING).getRandomItems(params);
    }
    private static String workBlocker(Villager v, ServerLevel l) {
        if (v.getVillagerData().getProfession() != net.minecraft.world.entity.npc.VillagerProfession.FISHERMAN) return "не рыбак";
        if (!l.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return "mobGriefing выключен";
        if (v.isSleeping()) return "житель спит";
        if (v.getTradingPlayer() != null) return "идёт торговля";
        if (v.getBrain().isActive(net.minecraft.world.entity.schedule.Activity.PANIC)) return "житель в панике";
        if (!v.getBrain().isActive(net.minecraft.world.entity.schedule.Activity.WORK)) return "сейчас не рабочее время";
        return null;
    }
    private static void tracePeriodically(Villager villager, String message) { if (villager.tickCount % 100 == 0) McFarmerDiagnostics.trace(villager, message); }
    private static ItemStack firstRod(McVillagerWorkInventory i,int level){for(int s=0;s<i.accessibleSlots(level);s++){ItemStack v=i.getStackInSlot(s);if(v.is(Items.FISHING_ROD)&&v.getDamageValue()<v.getMaxDamage()-1)return v;}return ItemStack.EMPTY;}
    private static boolean hasSpace(McVillagerWorkInventory i,int level){for(int s=0;s<i.accessibleSlots(level);s++){ItemStack v=i.getStackInSlot(s);if(v.isEmpty()||v.getCount()<v.getMaxStackSize())return true;}return false;}
    private static boolean insertAll(McVillagerWorkInventory i,int level,List<ItemStack> stacks){for(ItemStack a:stacks){ItemStack r=a.copy();for(int s=0;s<i.accessibleSlots(level)&&!r.isEmpty();s++)r=i.insertItem(s,r,true);if(!r.isEmpty())return false;}for(ItemStack a:stacks){ItemStack r=a.copy();for(int s=0;s<i.accessibleSlots(level)&&!r.isEmpty();s++)r=i.insertItem(s,r,false);}return true;}
    private static void splash(ServerLevel l,BlockPos p,net.minecraft.core.particles.ParticleOptions t,int count){l.sendParticles(t,p.getX()+.5D,p.getY()+1D,p.getZ()+.5D,count,.25D,.05D,.25D,.02D);}
    private static void cancel(Villager v,McVillagerWorkInventory i){v.getNavigation().stop();i.clearFisherWorkState();}
}
