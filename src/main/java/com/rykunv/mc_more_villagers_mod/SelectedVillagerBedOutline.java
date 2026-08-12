package com.rykunv.mc_more_villagers_mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.AABB;

import java.util.List;

public record SelectedVillagerBedOutline(BlockPos head, Direction facing) {
    public static BlockPos headPosition(BlockPos position, Direction facing, BedPart part) {
        return part == BedPart.FOOT ? position.relative(facing) : position;
    }

    public List<BlockPos> bedParts() {
        return List.of(head, head.relative(facing.getOpposite()));
    }

    public AABB bounds() {
        BlockPos foot = head.relative(facing.getOpposite());
        return new AABB(
                Math.min(head.getX(), foot.getX()),
                head.getY(),
                Math.min(head.getZ(), foot.getZ()),
                Math.max(head.getX(), foot.getX()) + 1.0D,
                head.getY() + 0.5625D,
                Math.max(head.getZ(), foot.getZ()) + 1.0D
        );
    }

    public AABB renderBounds() {
        return bounds().inflate(0.002D);
    }
}
