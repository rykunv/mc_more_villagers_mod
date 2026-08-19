package com.rykunv.mc_more_villagers_mod.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Makes a closed wooden gate/trapdoor traversable only for villagers. The change is
 * injected after vanilla has evaluated the node, so all other mob pathfinding stays untouched.
 */
@Mixin(WalkNodeEvaluator.class)
public final class McWalkNodeEvaluatorMixin {
    @Inject(method = "getCachedBlockType", at = @At("RETURN"), cancellable = true)
    private void mc_more_villagers_mod$makeAccessBlocksWalkableForVillagers(
            Mob mob, int x, int y, int z, CallbackInfoReturnable<BlockPathTypes> callback) {
        if (!(mob instanceof Villager)) return;
        BlockState state = mob.level().getBlockState(new BlockPos(x, y, z));
        boolean closedAccessBlock = (state.getBlock() instanceof FenceGateBlock
                || (state.getBlock() instanceof TrapDoorBlock && !state.is(Blocks.IRON_TRAPDOOR)))
                && state.hasProperty(BlockStateProperties.OPEN)
                && !state.getValue(BlockStateProperties.OPEN);
        if (closedAccessBlock) callback.setReturnValue(BlockPathTypes.WALKABLE_DOOR);
    }
}
