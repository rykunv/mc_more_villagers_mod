package com.rykunv.mc_more_villagers_mod;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ClientSelectedVillagerHudTest {
    @Test
    void formatsTheCompactVillagerInformationCard() {
        assertEquals("Информация о жителе", ClientSelectedVillagerHud.headerText());
        assertEquals("37 м. от вас", ClientSelectedVillagerHud.distanceText(37));
    }
}
