package com.rykunv.mc_more_villagers_mod;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.TradeWithVillagerEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.EntityMobGriefingEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = MoreVillagersMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class McVillagerWorkInventoryEvents {
    private static final ResourceLocation KEY = ResourceLocation.fromNamespaceAndPath(MoreVillagersMod.MOD_ID, "villager_work_inventory");
    private McVillagerWorkInventoryEvents() {}

    @SubscribeEvent public static void attach(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Villager) event.addCapability(KEY, new McVillagerWorkInventoryProvider());
    }

    @SubscribeEvent
    public static void prepareInventorySales(PlayerInteractEvent.EntityInteract event) {
        if (event.getEntity() instanceof net.minecraft.server.level.ServerPlayer player
                && event.getHand() == net.minecraft.world.InteractionHand.MAIN_HAND
                && !player.isShiftKeyDown()
                && event.getTarget() instanceof Villager villager
                && !villager.isBaby()) {
            McVillagerInventorySales.prepareForTrading(villager);
        }
    }

    @SubscribeEvent
    public static void refreshInventorySales(LivingEvent.LivingTickEvent event) {
        if (event.getEntity() instanceof Villager villager
                && !villager.level().isClientSide()
                && !villager.isBaby()) {
            McFarmerBrainIntegration.ensureInstalled(villager);
            villager.getCapability(McVillagerWorkInventoryCapability.CAPABILITY).ifPresent(inventory -> {
                inventory.migrateFarmerToolToInventory(villager.getVillagerData().getLevel());
                if (villager.tickCount % 20 == 0) {
                    inventory.compactForLevel(villager.getVillagerData().getLevel());
                    McVillagerInventorySales.prepareForTrading(villager);
                }
                McShepherdPastureWork.tick(villager, inventory);
                McFisherFishingWork.tick(villager, inventory);
                McFarmerBrainIntegration.syncVanillaWork(villager,
                        McVillagerWorkSuppressionPolicy.shouldSuppress(
                                inventory.farmerWorkState().isPresent(),
                                inventory.shepherdWorkState().isPresent(),
                                inventory.fisherWorkState().isPresent()));
                McVillagerActiveItem.refresh(villager, inventory);
            });
        }
    }

    /** Installs before the next brain tick for villagers that enter a server level. */
    @SubscribeEvent
    public static void installFarmerBrainBehavior(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide() && event.getEntity() instanceof Villager villager && !villager.isBaby()) {
            McFarmerBrainIntegration.ensureInstalled(villager);
        }
    }

    /** Stops vanilla HarvestFarmland from altering arbitrary crops for a mod-controlled farmer. */
    @SubscribeEvent
    public static void suppressVanillaFarmerCropWork(EntityMobGriefingEvent event) {
        if (!(event.getEntity() instanceof Villager villager)
                || villager.getVillagerData().getProfession() != net.minecraft.world.entity.npc.VillagerProfession.FARMER) {
            return;
        }
        villager.getCapability(McVillagerWorkInventoryCapability.CAPABILITY).ifPresent(inventory -> {
            if (McFarmerVanillaWorkPolicy.suppressVanillaCropWork(inventory.farmerField().isPresent())) {
                event.setResult(Event.Result.DENY);
            }
        });
    }

    /** Sends the same vanilla offer packet used when the trading screen opens, now with current XP. */
    @SubscribeEvent
    public static void refreshTradingScreenExperience(TradeWithVillagerEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)
                || !(event.getAbstractVillager() instanceof Villager villager)
                || (!(event.getMerchantOffer() instanceof McVillagerInventorySaleOffer)
                    && !(event.getMerchantOffer() instanceof McVillagerCareerPurchaseOffer))
                || !(player.containerMenu instanceof MerchantMenu)) {
            return;
        }
        player.sendMerchantOffers(player.containerMenu.containerId, villager.getOffers(),
                villager.getVillagerData().getLevel(), villager.getVillagerXp(),
                villager.showProgressBar(), villager.canRestock());
        villager.level().addFreshEntity(new ExperienceOrb(villager.level(), villager.getX(), villager.getY() + 0.5D,
                villager.getZ(), McVillagerPlayerTradeExperience.amountFor(villager.getVillagerData().getLevel(),
                villager.getVillagerXp())));
    }

}
