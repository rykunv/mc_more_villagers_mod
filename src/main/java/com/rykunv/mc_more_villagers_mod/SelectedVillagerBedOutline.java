package com.rykunv.mc_more_villagers_mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.BedPart;

import java.util.List;

public record SelectedVillagerBedOutline(BlockPos head, Direction facing) {
    public static BlockPos headPosition(BlockPos position, Direction facing, BedPart part) {
        return part == BedPart.FOOT ? position.relative(facing) : position;
    }

    public List<BlockPos> bedParts() {
        return List.of(head, head.relative(facing.getOpposite()));
    }
}
