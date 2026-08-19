package com.rykunv.mc_more_villagers_mod;

import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class McFarmerToolProgressionTest {
    private static ResourceLocation item(String name) {
        return ResourceLocation.withDefaultNamespace(name);
    }

    @Test
    void unlocksHoeTiersByVillagerLevel() {
        assertEquals(1, McFarmerToolProgression.maxHoeTier(1));
        assertEquals(2, McFarmerToolProgression.maxHoeTier(2));
        assertEquals(3, McFarmerToolProgression.maxHoeTier(3));
        assertEquals(4, McFarmerToolProgression.maxHoeTier(4));
        assertEquals(5, McFarmerToolProgression.maxHoeTier(5));
    }

    @Test
    void permitsGoldAtApprenticeAndNetheriteOnlyAtMaster() {
        assertTrue(McFarmerToolProgression.isHoeAllowed(2, item("golden_hoe")));
        assertFalse(McFarmerToolProgression.isHoeAllowed(2, item("iron_hoe")));
        assertTrue(McFarmerToolProgression.isHoeAllowed(3, item("iron_hoe")));
        assertFalse(McFarmerToolProgression.isHoeAllowed(4, item("netherite_hoe")));
        assertTrue(McFarmerToolProgression.isHoeAllowed(5, item("netherite_hoe")));
    }

    @Test
    void rejectsUnknownHoeIds() {
        assertFalse(McFarmerToolProgression.isHoeAllowed(5, item("modded_hoe")));
    }

    @Test
    void prefersGoldenHoeToStoneHoeBecauseItTillsFaster() {
        assertTrue(McFarmerToolProgression.selectionPriority(item("golden_hoe"))
                > McFarmerToolProgression.selectionPriority(item("stone_hoe")));
    }
}
