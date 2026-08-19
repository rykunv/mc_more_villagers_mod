package com.rykunv.mc_more_villagers_mod;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class McVillagerPlayerTradeExperienceTest {
    @Test
    void awardsOneExperienceForAnOrdinarySale() {
        assertEquals(1, McVillagerPlayerTradeExperience.amountFor(1, 9));
    }

    @Test
    void keepsTheVanillaFiveExperienceLevelUpBonus() {
        assertEquals(6, McVillagerPlayerTradeExperience.amountFor(1, 10));
    }

    @Test
    void doesNotAwardALevelUpBonusToAMasterVillager() {
        assertEquals(1, McVillagerPlayerTradeExperience.amountFor(5, 250));
    }
}
