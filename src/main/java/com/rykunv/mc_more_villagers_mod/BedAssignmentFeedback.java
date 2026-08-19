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
        String hotbarMessage = target.equals("Кровать") ? "Эта кровать уже назначена"
                : target.equals("Культура") ? "Эта культура уже выбрана" : "Это рабочее место уже назначено";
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

    public static BedAssignmentFeedback fieldFirstCorner() {
        return new BedAssignmentFeedback("Первый угол поля выбран", "Выберите второй угол поля.", false);
    }

    public static BedAssignmentFeedback fieldAssigned(McFarmerField field) {
        return new BedAssignmentFeedback("Поле назначено", "Размер поля: " + field.width() + "×" + field.length() + ".", false);
    }

    public static BedAssignmentFeedback fieldTooLarge() {
        return new BedAssignmentFeedback("Поле слишком большое", "Размер поля не может превышать 32×32 клетки.", true);
    }

    public static BedAssignmentFeedback fieldOnlyForFarmer() {
        return new BedAssignmentFeedback("Поле доступно только фермеру", "Сначала назначьте жителю профессию фермера.", true);
    }
    public static BedAssignmentFeedback pastureFirstCorner() { return new BedAssignmentFeedback("Первый угол пастбища выбран", "Выберите второй угол пастбища.", false); }
    public static BedAssignmentFeedback pastureAssigned(McShepherdPasture pasture) { return new BedAssignmentFeedback("Пастбище назначено", "Размер пастбища: " + pasture.width() + "×" + pasture.length() + ".", false); }
    public static BedAssignmentFeedback pastureTooLarge() { return new BedAssignmentFeedback("Пастбище слишком большое", "Размер пастбища не может превышать 32×32 клетки.", true); }
    public static BedAssignmentFeedback pastureOnlyForShepherd() { return new BedAssignmentFeedback("Пастбище доступно только пастуху", "Сначала назначьте жителю профессию пастуха.", true); }
    public static BedAssignmentFeedback fishingAssigned(BlockPos pos) { return new BedAssignmentFeedback("Место рыбалки назначено", "Рыбак будет ловить у воды: " + coordinates(pos) + ".", false); }
    public static BedAssignmentFeedback fishingOnlyForFisherman() { return new BedAssignmentFeedback("Рыбалка доступна только рыбаку", "Сначала назначьте жителю профессию рыбака.", true); }
    public static BedAssignmentFeedback fishingNeedsOpenWater() { return new BedAssignmentFeedback("Здесь нельзя рыбачить", "Выберите блок-источник открытой воды: с глубиной и свободным местом над водой.", true); }
    public static BedAssignmentFeedback cropAssigned(McFarmerCrop crop) {
        return new BedAssignmentFeedback("Культура выбрана", "Фермер будет выращивать: " + crop.name().toLowerCase(java.util.Locale.ROOT) + ".", false);
    }

    private static String coordinates(BlockPos pos) {
        return "x=" + pos.getX() + ", y=" + pos.getY() + ", z=" + pos.getZ();
    }
}
