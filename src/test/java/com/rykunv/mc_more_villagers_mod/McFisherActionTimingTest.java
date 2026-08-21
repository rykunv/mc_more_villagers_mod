package com.rykunv.mc_more_villagers_mod;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class McFisherActionTimingTest {
    @Test
    void givesNovicesTwentyToFortySecondsAndMastersFifteenToTwentyFiveSeconds() {
        assertEquals(800, McFisherActionTiming.waitTicks(1, 0, 0.0D));
        assertEquals(400, McFisherActionTiming.waitTicks(1, 0, 1.0D));
        assertEquals(500, McFisherActionTiming.waitTicks(5, 0, 0.0D));
        assertEquals(300, McFisherActionTiming.waitTicks(5, 0, 1.0D));
    }

    @Test
    void lureStillShortensTheWaitWithoutMakingFishingInstant() {
        assertEquals(200, McFisherActionTiming.waitTicks(5, 5, 1.0D));
    }
}
