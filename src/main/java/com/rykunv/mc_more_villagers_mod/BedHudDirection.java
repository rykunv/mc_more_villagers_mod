package com.rykunv.mc_more_villagers_mod;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

final class BedHudDirection {
    private BedHudDirection() {
    }

    static float rotationDegrees(Vec3 playerPosition, float playerYaw, BlockPos bedPos) {
        double deltaX = bedPos.getX() + 0.5D - playerPosition.x;
        double deltaZ = bedPos.getZ() + 0.5D - playerPosition.z;
        float bedYaw = (float) Math.toDegrees(Math.atan2(-deltaX, deltaZ));
        return normalizeDegrees(bedYaw - playerYaw);
    }

    static float normalizeDegrees(float degrees) {
        float normalized = degrees % 360.0F;
        if (normalized >= 180.0F) {
            normalized -= 360.0F;
        }
        if (normalized < -180.0F) {
            normalized += 360.0F;
        }
        return normalized == 0.0F ? 0.0F : normalized;
    }
}
