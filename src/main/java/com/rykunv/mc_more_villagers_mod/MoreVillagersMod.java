package com.rykunv.mc_more_villagers_mod;

import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.client.renderer.item.CompassItemPropertyFunction;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CompassItem;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;

@Mod(MoreVillagersMod.MOD_ID)
public class MoreVillagersMod {
    public static final String MOD_ID = "mc_more_villagers_mod";
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);
    public static final RegistryObject<Item> VILLAGE_COMPASS = ITEMS.register("mc_village_compass", () -> new VillageCompassItem(new Item.Properties().stacksTo(1)));
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, MOD_ID);
    public static final RegistryObject<MenuType<McVillagerWorkInventoryMenu>> VILLAGER_WORK_INVENTORY_MENU = MENUS.register("mc_villager_work_inventory", () -> IForgeMenuType.create(McVillagerWorkInventoryMenu::fromNetwork));

    public MoreVillagersMod(FMLJavaModLoadingContext context) {
        IEventBus modEventBus = context.getModEventBus();
        context.registerConfig(ModConfig.Type.CLIENT, MoreVillagersConfig.SPEC);
        MoreVillagersNetwork.register();
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> ClientDiagnosticsConfigScreen::register);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> ClientVillagerWorkInventoryScreenEvents::register);
        ITEMS.register(modEventBus);
        MENUS.register(modEventBus);
        modEventBus.addListener(this::addCreativeTabItem);
        modEventBus.addListener(this::registerCompassProperty);
        modEventBus.addListener(this::gatherData);
    }

    private void addCreativeTabItem(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(VILLAGE_COMPASS);
        }
    }

    private void registerCompassProperty(FMLClientSetupEvent event) {
        event.enqueueWork(() -> ItemProperties.register(VILLAGE_COMPASS.get(), ResourceLocation.withDefaultNamespace("angle"),
                new CompassItemPropertyFunction((level, stack, entity) -> VillageCompassTarget.readLodestoneTarget(stack.getTag()))));
    }

    private void gatherData(GatherDataEvent event) {
        event.getGenerator().addProvider(event.includeServer(), new McItemValueDataProvider(event.getGenerator().getPackOutput()));
    }
}
