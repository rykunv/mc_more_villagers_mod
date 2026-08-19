package com.rykunv.mc_more_villagers_mod;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import java.util.Optional;

/** Client-side copy of the currently selected shepherd pasture. */
public final class ClientShepherdPasturePreview {
    private static Optional<McShepherdPasture> pasture = Optional.empty();
    private static Optional<BlockPos> firstCorner = Optional.empty();
    private ClientShepherdPasturePreview() {}
    public static void update(Optional<McShepherdPasture> value) { pasture = value; }
    public static void handleContextBlock(BlockPos position) {
        if (ClientVillagerAssignmentModeEvents.mode() != VillagerAssignmentMode.PASTURE) return;
        if (firstCorner.isPresent()) firstCorner = Optional.empty(); else firstCorner = Optional.of(position);
    }
    public static void clear() { firstCorner = Optional.empty(); }
    static Optional<McShepherdPasture> current() { return pasture; }
    static Optional<McShepherdPasture> currentPreview() {
        Minecraft minecraft = Minecraft.getInstance();
        if (firstCorner.isEmpty() || minecraft.player == null || !(minecraft.hitResult instanceof net.minecraft.world.phys.BlockHitResult hit)
                || minecraft.player.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(hit.getBlockPos())) > 36.0D) return Optional.empty();
        return Optional.of(McShepherdPasture.between(firstCorner.orElseThrow(), hit.getBlockPos()));
    }
}
