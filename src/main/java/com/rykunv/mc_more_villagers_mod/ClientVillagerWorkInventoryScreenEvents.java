package com.rykunv.mc_more_villagers_mod;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraft.client.gui.screens.MenuScreens;

@Mod.EventBusSubscriber(modid = MoreVillagersMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ClientVillagerWorkInventoryScreenEvents {
    public static void register() {}
    @SubscribeEvent public static void registerScreens(FMLClientSetupEvent event) { event.enqueueWork(() -> MenuScreens.register(MoreVillagersMod.VILLAGER_WORK_INVENTORY_MENU.get(), ClientVillagerWorkInventoryScreen::new)); }
}
