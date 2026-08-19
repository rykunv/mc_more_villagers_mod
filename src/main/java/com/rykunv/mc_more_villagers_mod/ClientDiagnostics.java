package com.rykunv.mc_more_villagers_mod;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraftforge.fml.loading.FMLPaths;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class ClientDiagnostics {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Path LOG_FILE = FMLPaths.GAMEDIR.get().resolve("logs").resolve("mc_more_villagers_mod-diagnostics.log");
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private ClientDiagnostics() {
    }

    public static void show(BedAssignmentFeedback feedback) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return;
        }
        minecraft.player.displayClientMessage(Component.literal(feedback.hotbarMessage()).withStyle(feedback.isError() ? net.minecraft.ChatFormatting.RED : net.minecraft.ChatFormatting.WHITE), true);
        if (!MoreVillagersConfig.DETAILED_DIAGNOSTICS.get()) {
            return;
        }
        minecraft.player.displayClientMessage(Component.literal("[More Villagers] " + feedback.detailedMessage()).withStyle(feedback.isError() ? net.minecraft.ChatFormatting.RED : net.minecraft.ChatFormatting.WHITE), false);
        writeToFile(feedback.detailedMessage());
    }

    /** Detailed work trace deliberately stays in the file, rather than flooding the chat. */
    public static void trace(String message) {
        if (MoreVillagersConfig.DETAILED_DIAGNOSTICS.get()) writeToFile(message);
    }

    private static void writeToFile(String message) {
        try {
            Files.createDirectories(LOG_FILE.getParent());
            Files.writeString(LOG_FILE, "[" + LocalDateTime.now().format(TIME_FORMAT) + "] " + message + System.lineSeparator(), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException exception) {
            LOGGER.warn("Не удалось записать диагностику mc_more_villagers_mod в файл", exception);
        }
    }
}
