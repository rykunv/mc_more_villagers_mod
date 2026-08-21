package com.rykunv.mc_more_villagers_mod;

import net.minecraft.core.BlockPos;

import java.util.ArrayList;
import java.util.List;

/** Candidate ground blocks around a selected fishing-water block, nearest first. */
public final class McFisherShoreSearchPolicy {
    private static final int SEARCH_RADIUS = 3;

    private McFisherShoreSearchPolicy() {}

    public static List<BlockPos> candidates(BlockPos water) {
        List<BlockPos> candidates = new ArrayList<>();
        for (int distance = 1; distance <= SEARCH_RADIUS; distance++) {
            for (int x = -distance; x <= distance; x++) {
                for (int z = -distance; z <= distance; z++) {
                    if (Math.max(Math.abs(x), Math.abs(z)) == distance) {
                        candidates.add(water.offset(x, 0, z));
                    }
                }
            }
        }
        return candidates;
    }
}
