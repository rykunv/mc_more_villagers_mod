package com.rykunv.mc_more_villagers_mod;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class McFarmerWalkabilityTest {
    @Test
    void treatsEmptyCollisionAsPassableAndSolidCollisionAsObstacle() {
        assertTrue(McFarmerWalkability.isCollisionFree(true));
        assertFalse(McFarmerWalkability.isCollisionFree(false));
    }
}
