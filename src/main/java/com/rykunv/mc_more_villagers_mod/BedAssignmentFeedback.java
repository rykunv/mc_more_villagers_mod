package com.rykunv.mc_more_villagers_mod;

import net.minecraft.core.BlockPos;

public record BedAssignmentFeedback(String hotbarMessage, String detailedMessage) {
    public static BedAssignmentFeedback selected() {
        return new BedAssignmentFeedback("Житель выбран.", "Житель выбран. Выберите свободную кровать.");
    }

    public static BedAssignmentFeedback cancelled() {
        return new BedAssignmentFeedback("Выбор жителя отменён.", "Выбор жителя отменён.");
    }

    public static BedAssignmentFeedback assigned(BlockPos bedPos) {
        return new BedAssignmentFeedback("Кровать назначена.", "Кровать назначена: " + coordinates(bedPos) + ".");
    }

    public static BedAssignmentFeedback released(BlockPos bedPos) {
        return new BedAssignmentFeedback("Дом жителя снят.", "Привязка к кровати снята: " + coordinates(bedPos) + ".");
    }

    public static BedAssignmentFeedback bedUnavailable(BlockPos bedPos) {
        return new BedAssignmentFeedback("Не удалось назначить кровать.", "Кровать недоступна или уже закреплена: " + coordinates(bedPos) + ".");
    }

    public static BedAssignmentFeedback villagerUnavailable() {
        return new BedAssignmentFeedback("Не удалось изменить кровать.", "Житель сейчас не может изменить привязку к кровати.");
    }

    private static String coordinates(BlockPos pos) {
        return "x=" + pos.getX() + ", y=" + pos.getY() + ", z=" + pos.getZ();
    }
}
