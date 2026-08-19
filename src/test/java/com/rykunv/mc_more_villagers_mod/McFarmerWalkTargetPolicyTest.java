package com.rykunv.mc_more_villagers_mod;

import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class McFarmerWalkTargetPolicyTest {
    private static final BlockPos FIELD = new BlockPos(10, 64, 10);

    @Test
    void restoresFieldRouteWhenVanillaReplacesIt() {
        assertTrue(McFarmerWalkTargetPolicy.shouldWrite(FIELD, Optional.empty()));
        assertTrue(McFarmerWalkTargetPolicy.shouldWrite(FIELD, Optional.of(new BlockPos(2, 64, 2))));
        assertFalse(McFarmerWalkTargetPolicy.shouldWrite(FIELD, Optional.of(FIELD)));
    }

}
