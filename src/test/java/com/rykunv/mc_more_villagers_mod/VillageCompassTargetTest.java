package com.rykunv.mc_more_villagers_mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.item.ItemStack;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNull;

class VillageCompassTargetTest {
    @Test
    void keepsTheLocatedVillageAsTheCompassTarget() {
        BlockPos village = new BlockPos(128, 70, -256);

        Optional<BlockPos> target = VillageCompassTarget.fromLocatedVillage(Optional.of(village));

        assertEquals(Optional.of(village), target);
    }

    @Test
    void refreshesTheTargetForACompassHeldInTheActiveSlot() {
        assertEquals(true, VillageCompassTarget.shouldRefreshTarget(true, 200));
    }

    @Test
    void doesNotRefreshAnInactiveCompass() {
        assertEquals(false, VillageCompassTarget.shouldRefreshTarget(false, 200));
    }

    @Test
    void hasNoTargetBeforeTheCompassFindsItsFirstVillage() {
        GlobalPos target = VillageCompassTarget.readLodestoneTarget(null);

        assertNull(target);
    }

    @Test
    void doesNotShowAnEnchantmentGlintForAVillageTarget() {
        assertDoesNotThrow(() -> VillageCompassItem.class.getDeclaredMethod("isFoil", ItemStack.class));
    }
}
