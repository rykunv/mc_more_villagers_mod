package com.rykunv.mc_more_villagers_mod;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class McShepherdWorkActionTest {
    @Test
    void shearsBeforeBreedingAndIdlesWithoutTools() {
        assertEquals(McShepherdWorkAction.SHEAR, McShepherdWorkAction.choose(true, true, true, true));
        assertEquals(McShepherdWorkAction.BREED, McShepherdWorkAction.choose(false, true, true, true));
        assertEquals(McShepherdWorkAction.NONE, McShepherdWorkAction.choose(false, false, true, true));
    }
}
