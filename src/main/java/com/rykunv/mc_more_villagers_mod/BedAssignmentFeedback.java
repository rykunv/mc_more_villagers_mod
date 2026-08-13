package com.rykunv.mc_more_villagers_mod;

import net.minecraft.core.BlockPos;

public record BedAssignmentFeedback(String hotbarMessage, String detailedMessage, boolean isError) {
    public static BedAssignmentFeedback selected() {
        return new BedAssignmentFeedback("Житель выбран", "Житель выбран. Выберите кровать.", false);
    }

    public static BedAssignmentFeedback cancelled() {
        return new BedAssignmentFeedback("Выбор жителя отменён", "Выбор жителя отменён.", false);
    }

    public static BedAssignmentFeedback assigned(BlockPos bedPos) {
        return new BedAssignmentFeedback("Кровать назначена", "Кровать назначена: " + coordinates(bedPos) + ".", false);
    }

    public static BedAssignmentFeedback released(BlockPos bedPos) {
        return new BedAssignmentFeedback("Кровать отвязана", "Привязка к кровати снята: " + coordinates(bedPos) + ".", false);
    }

    public static BedAssignmentFeedback alreadyAssigned(String target) {
        String hotbarMessage = target.equals("Кровать") ? "Эта кровать уже назначена" : "Это рабочее место уже назначено";
        return new BedAssignmentFeedback(hotbarMessage, target + " уже назначено этому жителю. Выбор сохранён.", false);
    }

    public static BedAssignmentFeedback bedUnavailable(BlockPos bedPos) {
        return new BedAssignmentFeedback("Эта кровать сейчас занята", "Кровать занята, но её владельца не удалось безопасно найти: " + coordinates(bedPos) + ".", true);
    }

    public static BedAssignmentFeedback villagerUnavailable() {
        return new BedAssignmentFeedback("Житель сейчас не может сменить кровать", "Житель спит, паникует, участвует в рейде или прячется.", true);
    }

    public static BedAssignmentFeedback currentOwnerUnavailable() {
        return new BedAssignmentFeedback("Сначала дождитесь, пока другой житель освободит кровать", "Прежний владелец кровати сейчас спит, паникует, участвует в рейде или прячется.", true);
    }

    public static BedAssignmentFeedback notABed() {
        return new BedAssignmentFeedback("Это не кровать жителя", "Выберите целую кровать, которую Minecraft распознаёт как домашний POI.", true);
    }

    private static String coordinates(BlockPos pos) {
        return "x=" + pos.getX() + ", y=" + pos.getY() + ", z=" + pos.getZ();
    }
}
