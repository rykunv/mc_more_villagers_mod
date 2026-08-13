package com.rykunv.mc_more_villagers_mod;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = MoreVillagersMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ClientVillagerAssignmentModeKey {
    public static final KeyMapping TOGGLE_MODE = new KeyMapping(
            "key.mc_more_villagers_mod.toggle_assignment_mode",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_V,
            "key.categories.mc_more_villagers_mod"
    );
    public static final KeyMapping OPEN_WORK_INVENTORY = new KeyMapping(
            "key.mc_more_villagers_mod.open_work_inventory", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_I, "key.categories.mc_more_villagers_mod");

    private ClientVillagerAssignmentModeKey() {
    }

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent event) {
        event.register(TOGGLE_MODE);
        event.register(OPEN_WORK_INVENTORY);
    }
}
