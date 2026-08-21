package com.rykunv.mc_more_villagers_mod;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class McFisherWorkStateTest {
    @Test
    void castingPhaseKeepsRodVisible() {
        assertTrue(McFisherWorkState.Phase.CASTING.usesRod());
        assertTrue(!McFisherWorkState.Phase.COOLDOWN.usesRod());
    }
}
