package com.rykunv.mc_more_villagers_mod;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.npc.VillagerProfession;

import java.util.Optional;
import java.util.UUID;

public record ProfessionChangeProposal(UUID villagerId, BlockPos workplace, VillagerProfession profession,
                                      Optional<UUID> currentOwnerId, long expiresAt) {
    public boolean isActive(long gameTime) {
        return gameTime < expiresAt;
    }
}
