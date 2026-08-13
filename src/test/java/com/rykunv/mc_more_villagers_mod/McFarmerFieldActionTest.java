package com.rykunv.mc_more_villagers_mod;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class McFarmerFieldActionTest {
    @Test
    void harvestsBeforePlantingAndTillingWhenSeedsAndSpaceExist() {
        assertEquals(McFarmerFieldAction.HARVEST, McFarmerFieldAction.choose(true, true, true, true, true));
    }

    @Test
    void leavesMatureCropUntouchedWhenItCannotBeReplanted() {
        assertEquals(McFarmerFieldAction.NONE, McFarmerFieldAction.choose(true, false, false, false, true));
    }

    @Test
    void plantsBeforeTilling() {
        assertEquals(McFarmerFieldAction.PLANT, McFarmerFieldAction.choose(false, true, true, true, true));
    }

    @Test
    void tillsOnlyWithAHoe() {
        assertEquals(McFarmerFieldAction.NONE, McFarmerFieldAction.choose(false, true, false, true, false));
        assertEquals(McFarmerFieldAction.TILL, McFarmerFieldAction.choose(false, true, false, true, true));
    }
}
