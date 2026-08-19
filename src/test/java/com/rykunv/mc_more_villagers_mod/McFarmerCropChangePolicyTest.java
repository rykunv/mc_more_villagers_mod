package com.rykunv.mc_more_villagers_mod;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class McFarmerCropChangePolicyTest {
    @Test void doesNotAskForTheFirstCrop() { assertFalse(McFarmerCropChangePolicy.requiresConfirmation(null, McFarmerCropChoice.Kind.WHEAT)); }
    @Test void doesNotAskForTheSameCrop() { assertFalse(McFarmerCropChangePolicy.requiresConfirmation(McFarmerCropChoice.Kind.CARROT, McFarmerCropChoice.Kind.CARROT)); }
    @Test void asksBeforeReplacingAnExistingCrop() { assertTrue(McFarmerCropChangePolicy.requiresConfirmation(McFarmerCropChoice.Kind.WHEAT, McFarmerCropChoice.Kind.POTATO)); }
}
