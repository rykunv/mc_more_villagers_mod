package com.rykunv.mc_more_villagers_mod;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.fml.ModLoadingContext;

public final class ClientDiagnosticsConfigScreen extends Screen {
    private final Screen parent;

    private ClientDiagnosticsConfigScreen(Screen parent) {
        super(Component.literal("More Villagers — настройки"));
        this.parent = parent;
    }

    public static void register() {
        ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class, () -> new ConfigScreenHandler.ConfigScreenFactory(ClientDiagnosticsConfigScreen::new));
    }

    @Override
    protected void init() {
        addRenderableWidget(Button.builder(settingLabel(), button -> {
                    MoreVillagersConfig.DETAILED_DIAGNOSTICS.set(!MoreVillagersConfig.DETAILED_DIAGNOSTICS.get());
                    MoreVillagersConfig.SPEC.save();
                    button.setMessage(settingLabel());
                })
                .bounds(width / 2 - 150, height / 2 - 12, 300, 20)
                .build());
        addRenderableWidget(Button.builder(Component.literal("Готово"), button -> onClose())
                .bounds(width / 2 - 75, height / 2 + 20, 150, 20)
                .build());
    }

    private Component settingLabel() {
        return Component.literal("Подробная диагностика: " + (MoreVillagersConfig.DETAILED_DIAGNOSTICS.get() ? "ВКЛ" : "ВЫКЛ"));
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
