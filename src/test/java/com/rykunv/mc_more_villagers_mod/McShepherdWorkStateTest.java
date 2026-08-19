package com.rykunv.mc_more_villagers_mod;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class McShepherdWorkStateTest {
    @Test
    void advancesACompleteBreedingJobThroughTwoSeparateFeedings() {
        assertEquals(McShepherdWorkState.Phase.BREED_SECOND_WALK,
                McShepherdWorkState.nextAfterCompletion(McShepherdWorkState.Phase.BREED_FIRST_WAIT));
        assertNull(McShepherdWorkState.nextAfterCompletion(McShepherdWorkState.Phase.BREED_SECOND_WAIT));
    }

    @Test
    void completesShearingWithoutASecondAnimalStage() {
        assertNull(McShepherdWorkState.nextAfterCompletion(McShepherdWorkState.Phase.SHEAR_WAIT));
    }
}
