package com.rykunv.mc_more_villagers_mod;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class McFarmerIdleReturnTest {
    @Test
    void returnsOnlyWhenThereIsNoFieldWorkAndComposterIsReachableInCurrentWorld() {
        assertTrue(McFarmerIdleReturn.shouldReturnToComposter(false, true, false));
        assertFalse(McFarmerIdleReturn.shouldReturnToComposter(true, true, false));
        assertFalse(McFarmerIdleReturn.shouldReturnToComposter(false, false, false));
        assertFalse(McFarmerIdleReturn.shouldReturnToComposter(false, true, true));
    }
}
