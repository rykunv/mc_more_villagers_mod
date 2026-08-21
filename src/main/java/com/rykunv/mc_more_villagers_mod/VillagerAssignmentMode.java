package com.rykunv.mc_more_villagers_mod;

public enum VillagerAssignmentMode {
    BED("Кровать"),
    PROFESSION("Профессия"),
    FIELD("Поле"),
    PASTURE("Пастбище"),
    FISHING("Рыбалка");

    private final String displayName;

    VillagerAssignmentMode(String displayName) {
        this.displayName = displayName;
    }

    public VillagerAssignmentMode next() {
        return switch (this) {
            case BED -> PROFESSION;
            case PROFESSION -> FIELD;
            case FIELD -> BED;
            case PASTURE -> BED;
            case FISHING -> BED;
        };
    }

    public VillagerAssignmentMode nextFor(boolean farmer) {
        return nextFor(farmer, false);
    }

    public VillagerAssignmentMode nextFor(boolean farmer, boolean shepherd) {
        return nextFor(farmer, shepherd, false);
    }

    public VillagerAssignmentMode nextFor(boolean farmer, boolean shepherd, boolean fisherman) {
        if (farmer) return this == PASTURE ? BED : next();
        if (shepherd) return switch (this) { case BED -> PROFESSION; case PROFESSION -> PASTURE; case FIELD, PASTURE, FISHING -> BED; };
        if (fisherman) return switch (this) { case BED -> PROFESSION; case PROFESSION -> FISHING; case FIELD, PASTURE, FISHING -> BED; };
        return this == BED ? PROFESSION : BED;
    }

    public String displayName() {
        return displayName;
    }
}
