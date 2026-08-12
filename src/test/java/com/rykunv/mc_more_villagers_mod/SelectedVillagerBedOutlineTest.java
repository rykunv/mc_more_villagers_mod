package com.rykunv.mc_more_villagers_mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.AABB;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SelectedVillagerBedOutlineTest {
    @Test
    void returnsHeadAndFootPositionsForTheSelectedBed() {
        SelectedVillagerBedOutline outline = new SelectedVillagerBedOutline(new BlockPos(12, 64, -8), Direction.EAST);

        assertEquals(List.of(new BlockPos(12, 64, -8), new BlockPos(11, 64, -8)), outline.bedParts());
    }

    @Test
    void normalizesTheFootPositionToTheHeadPosition() {
        BlockPos foot = new BlockPos(11, 64, -8);

        assertEquals(new BlockPos(12, 64, -8), SelectedVillagerBedOutline.headPosition(foot, Direction.EAST, BedPart.FOOT));
    }

    @Test
    void createsOneLowOutlineAroundTheWholeEastWestBed() {
        SelectedVillagerBedOutline outline = new SelectedVillagerBedOutline(new BlockPos(12, 64, -8), Direction.EAST);

        assertEquals(new AABB(11.0D, 64.0D, -8.0D, 13.0D, 64.5625D, -7.0D), outline.bounds());
    }

    @Test
    void movesTheRenderedOutlineSlightlyOutsideTheBedSurface() {
        SelectedVillagerBedOutline outline = new SelectedVillagerBedOutline(new BlockPos(12, 64, -8), Direction.EAST);

        assertEquals(new AABB(10.998D, 63.998D, -8.002D, 13.002D, 64.5645D, -6.998D), outline.renderBounds());
    }
}
