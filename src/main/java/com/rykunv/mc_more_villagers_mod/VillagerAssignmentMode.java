package com.rykunv.mc_more_villagers_mod;

public enum VillagerAssignmentMode {
    BED("Кровать"),
    PROFESSION("Профессия");

    private final String displayName;

    VillagerAssignmentMode(String displayName) {
        this.displayName = displayName;
    }

    public VillagerAssignmentMode next() {
        return this == BED ? PROFESSION : BED;
    }

    public String displayName() {
        return displayName;
    }
}
