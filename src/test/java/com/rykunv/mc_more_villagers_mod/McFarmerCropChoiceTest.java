package com.rykunv.mc_more_villagers_mod;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class McFarmerCropChoiceTest {
    @Test
    void choosesTheLargestSeedReserve() {
        assertEquals(McFarmerCropChoice.Kind.POTATO, McFarmerCropChoice.choose(Map.of(
                McFarmerCropChoice.Kind.WHEAT, 12,
                McFarmerCropChoice.Kind.CARROT, 4,
                McFarmerCropChoice.Kind.POTATO, 25
        ), 0));
    }

    @Test
    void usesVanillaOrderToBreakATie() {
        assertEquals(McFarmerCropChoice.Kind.WHEAT, McFarmerCropChoice.choose(Map.of(
                McFarmerCropChoice.Kind.WHEAT, 8,
                McFarmerCropChoice.Kind.CARROT, 8
        ), 3));
    }

    @Test
    void choosesDeterministicFallbackWhenThereAreNoSeeds() {
        assertEquals(McFarmerCropChoice.Kind.BEETROOT, McFarmerCropChoice.choose(Map.of(), 3));
    }
}
