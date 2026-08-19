package com.rykunv.mc_more_villagers_mod;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class McShepherdActionTimingTest {
    @Test
    void givesAVisibleTwoSecondActionToNovicesAndOneSecondActionToMasters() {
        assertEquals(40, McShepherdActionTiming.shearTicks(1));
        assertEquals(30, McShepherdActionTiming.shearTicks(3));
        assertEquals(20, McShepherdActionTiming.shearTicks(5));
        assertEquals(40, McShepherdActionTiming.feedTicks(1));
        assertEquals(30, McShepherdActionTiming.feedTicks(3));
        assertEquals(20, McShepherdActionTiming.feedTicks(6));
    }
}
