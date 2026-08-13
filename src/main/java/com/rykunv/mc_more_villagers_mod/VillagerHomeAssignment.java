package com.rykunv.mc_more_villagers_mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.Level;

import java.util.Optional;

public final class VillagerHomeAssignment {
    private VillagerHomeAssignment() {
    }

    public static boolean isCurrentHome(Optional<GlobalPos> home, ResourceKey<Level> dimension, BlockPos bedPos) {
        return isCurrentHomeReference(
                home.map(currentHome -> new HomeReference(currentHome.dimension().location(), currentHome.pos())),
                dimension.location(),
                bedPos
        );
    }

    static boolean isCurrentHomeReference(Optional<HomeReference> home, ResourceLocation dimension, BlockPos bedPos) {
        return home.filter(currentHome -> currentHome.dimension().equals(dimension))
                .map(HomeReference::bedPos)
                .filter(bedPos::equals)
                .isPresent();
    }

    public static boolean assignOrRelease(ServerLevel level, Villager villager, BlockPos bedPos) {
        Optional<GlobalPos> currentHome = villager.getBrain().getMemory(MemoryModuleType.HOME);
        PoiManager poiManager = level.getPoiManager();

        if (isCurrentHome(currentHome, level.dimension(), bedPos)) {
            poiManager.release(bedPos);
            villager.getBrain().eraseMemory(MemoryModuleType.HOME);
            return true;
        }

        Optional<ServerLevel> currentHomeLevel = currentHome.map(home -> level.getServer().getLevel(home.dimension()));
        if (currentHome.isPresent() && currentHomeLevel.isEmpty()) {
            return false;
        }

        Optional<BlockPos> claimedBed = poiManager.take(
                poiType -> poiType.is(PoiTypes.HOME),
                (poiType, poiPos) -> isSelectedBedPoi(poiType, poiPos, bedPos),
                bedPos,
                1
        );
        if (claimedBed.isEmpty()) {
            return false;
        }

        currentHome.ifPresent(home -> currentHomeLevel.orElseThrow().getPoiManager().release(home.pos()));
        villager.getBrain().setMemory(MemoryModuleType.HOME, GlobalPos.of(level.dimension(), bedPos));
        return true;
    }

    static boolean isSelectedBedPoi(Holder<PoiType> poiType, BlockPos poiPos, BlockPos selectedBed) {
        return poiPos.equals(selectedBed);
    }

    static boolean ownsBed(HomeReference home, ResourceLocation dimension, BlockPos bedPos) {
        return home.dimension().equals(dimension) && home.bedPos().equals(bedPos);
    }

    public static boolean ownsBed(Optional<GlobalPos> home, ResourceKey<Level> dimension, BlockPos bedPos) {
        return home.map(currentHome -> new HomeReference(currentHome.dimension().location(), currentHome.pos()))
                .map(reference -> ownsBed(reference, dimension.location(), bedPos))
                .orElse(false);
    }

    public static void releaseHome(ServerLevel level, Villager villager) {
        Optional<GlobalPos> home = villager.getBrain().getMemory(MemoryModuleType.HOME);
        home.ifPresent(currentHome -> {
            ServerLevel homeLevel = level.getServer().getLevel(currentHome.dimension());
            if (homeLevel != null) {
                homeLevel.getPoiManager().release(currentHome.pos());
            }
        });
        villager.getBrain().eraseMemory(MemoryModuleType.HOME);
    }

    public static boolean restoreHome(ServerLevel level, Villager villager, GlobalPos home) {
        ServerLevel homeLevel = level.getServer().getLevel(home.dimension());
        if (homeLevel == null) {
            return false;
        }
        Optional<BlockPos> reclaimedBed = homeLevel.getPoiManager().take(
                poiType -> poiType.is(PoiTypes.HOME),
                (poiType, poiPos) -> isSelectedBedPoi(poiType, poiPos, home.pos()),
                home.pos(),
                1
        );
        if (reclaimedBed.isEmpty()) {
            return false;
        }
        villager.getBrain().setMemory(MemoryModuleType.HOME, home);
        return true;
    }

    record HomeReference(ResourceLocation dimension, BlockPos bedPos) {
    }
}
