package com.rykunv.mc_more_villagers_mod;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;

import java.util.Optional;

/** Client-only first corner used solely to draw the field preview before the second click. */
public final class ClientFarmerFieldPreview {
    private static Optional<BlockPos> firstCorner = Optional.empty();
    private static Optional<McFarmerField> assignedField = Optional.empty();

    private ClientFarmerFieldPreview() {}

    public static void handleContextBlock(BlockPos pos) {
        if (ClientVillagerAssignmentModeEvents.mode() != VillagerAssignmentMode.FIELD) return;
        if (firstCorner.isPresent()) firstCorner = Optional.empty(); else firstCorner = Optional.of(pos);
    }

    public static void clear() {
        firstCorner = Optional.empty();
    }

    public static void updateAssignedField(Optional<McFarmerField> field) {
        assignedField = field;
    }

    static Optional<McFarmerField> assignedField() {
        return assignedField;
    }

    static Optional<McFarmerField> currentPreview() {
        Minecraft minecraft = Minecraft.getInstance();
        if (firstCorner.isEmpty() || minecraft.player == null || !(minecraft.hitResult instanceof net.minecraft.world.phys.BlockHitResult hit)
                || hit.getType() != net.minecraft.world.phys.HitResult.Type.BLOCK
                || minecraft.player.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(hit.getBlockPos())) > 36.0D) return Optional.empty();
        return Optional.of(McFarmerField.between(firstCorner.orElseThrow(), hit.getBlockPos()));
    }
}
