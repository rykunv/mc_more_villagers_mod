package com.rykunv.mc_more_villagers_mod;

import java.util.UUID;

public record FarmerCropChangeProposal(UUID villagerId, McFarmerCrop crop, long expiresAt) {
    public boolean isActive(long gameTime) { return gameTime <= expiresAt; }
}
