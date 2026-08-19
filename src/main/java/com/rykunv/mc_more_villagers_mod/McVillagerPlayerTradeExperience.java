package com.rykunv.mc_more_villagers_mod;

/** Player XP for career-inventory sales: one point, plus vanilla's level-up bonus. */
public final class McVillagerPlayerTradeExperience {
    private static final int SALE_EXPERIENCE = 1;
    private static final int LEVEL_UP_BONUS = 5;
    /** Vanilla 1.20.1 XP thresholds for levels 1 through 4. */
    private static final int[] NEXT_LEVEL_XP = {0, 10, 70, 150, 250};

    private McVillagerPlayerTradeExperience() {
    }

    public static int amountFor(int villagerLevel, int villagerXp) {
        return SALE_EXPERIENCE + (villagerLevel >= 1 && villagerLevel < NEXT_LEVEL_XP.length
                && villagerXp >= NEXT_LEVEL_XP[villagerLevel] ? LEVEL_UP_BONUS : 0);
    }
}
