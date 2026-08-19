package com.rykunv.mc_more_villagers_mod;

public enum VillagerAssignmentMode {
    BED("Кровать"),
    PROFESSION("Профессия"),
    FIELD("Поле");

    private final String displayName;

    VillagerAssignmentMode(String displayName) {
        this.displayName = displayName;
    }

    public VillagerAssignmentMode next() {
        return switch (this) {
            case BED -> PROFESSION;
            case PROFESSION -> FIELD;
            case FIELD -> BED;
        };
    }

    public VillagerAssignmentMode nextFor(boolean farmer) {
        if (farmer) {
            return next();
        }
        return this == BED ? PROFESSION : BED;
    }

    public String displayName() {
        return displayName;
    }
}
