package com.rykunv.mc_more_villagers_mod;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.NbtOps;
import net.minecraft.tags.StructureTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CompassItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;

import java.util.Optional;

public class VillageCompassItem extends CompassItem {
    private static final int SEARCH_RADIUS = 10_000;

    public VillageCompassItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return false;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, net.minecraft.world.entity.Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, level, entity, slot, selected);
        if (!level.isClientSide && selected && entity instanceof Player player && level instanceof ServerLevel serverLevel
                && VillageCompassTarget.shouldRefreshTarget(selected, level.getGameTime())) {
            Optional<BlockPos> target = VillageCompassTarget.fromLocatedVillage(
                    Optional.ofNullable(serverLevel.findNearestMapStructure(StructureTags.VILLAGE, player.blockPosition(), SEARCH_RADIUS, false))
            );
            target.ifPresentOrElse(
                    village -> {
                        stack.getOrCreateTag().put(CompassItem.TAG_LODESTONE_POS, NbtUtils.writeBlockPos(village));
                        Level.RESOURCE_KEY_CODEC.encodeStart(NbtOps.INSTANCE, serverLevel.dimension())
                                .result()
                                .ifPresent(tag -> stack.getOrCreateTag().put(CompassItem.TAG_LODESTONE_DIMENSION, tag));
                        stack.getOrCreateTag().putBoolean(CompassItem.TAG_LODESTONE_TRACKED, false);
                    },
                    () -> stack.getOrCreateTag().remove(CompassItem.TAG_LODESTONE_POS)
            );
        }
    }
}
