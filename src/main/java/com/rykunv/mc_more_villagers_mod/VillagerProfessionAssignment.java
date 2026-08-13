package com.rykunv.mc_more_villagers_mod;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.trading.MerchantOffers;
import java.util.Map;
import java.util.Optional;

public final class VillagerProfessionAssignment {
    private static final Map<String, String> PROFESSIONS = Map.ofEntries(
            Map.entry("armorer", "armorer"), Map.entry("butcher", "butcher"),
            Map.entry("cartographer", "cartographer"), Map.entry("cleric", "cleric"),
            Map.entry("farmer", "farmer"), Map.entry("fisherman", "fisherman"),
            Map.entry("fletcher", "fletcher"), Map.entry("leatherworker", "leatherworker"),
            Map.entry("librarian", "librarian"), Map.entry("mason", "mason"),
            Map.entry("shepherd", "shepherd"), Map.entry("toolsmith", "toolsmith"),
            Map.entry("weaponsmith", "weaponsmith")
    );

    private VillagerProfessionAssignment() {
    }

    public static Optional<String> professionIdForPoiId(ResourceLocation poiId) {
        return poiId.getNamespace().equals("minecraft")
                ? Optional.ofNullable(PROFESSIONS.get(poiId.getPath()))
                : Optional.empty();
    }

    public static Optional<VillagerProfession> vanillaProfession(String professionId) {
        return switch (professionId) {
            case "armorer" -> Optional.of(VillagerProfession.ARMORER);
            case "butcher" -> Optional.of(VillagerProfession.BUTCHER);
            case "cartographer" -> Optional.of(VillagerProfession.CARTOGRAPHER);
            case "cleric" -> Optional.of(VillagerProfession.CLERIC);
            case "farmer" -> Optional.of(VillagerProfession.FARMER);
            case "fisherman" -> Optional.of(VillagerProfession.FISHERMAN);
            case "fletcher" -> Optional.of(VillagerProfession.FLETCHER);
            case "leatherworker" -> Optional.of(VillagerProfession.LEATHERWORKER);
            case "librarian" -> Optional.of(VillagerProfession.LIBRARIAN);
            case "mason" -> Optional.of(VillagerProfession.MASON);
            case "shepherd" -> Optional.of(VillagerProfession.SHEPHERD);
            case "toolsmith" -> Optional.of(VillagerProfession.TOOLSMITH);
            case "weaponsmith" -> Optional.of(VillagerProfession.WEAPONSMITH);
            default -> Optional.empty();
        };
    }

    public static Optional<VillagerProfession> professionAt(ServerLevel level, BlockPos pos) {
        return level.getPoiManager().getType(pos)
                .flatMap(holder -> holder.unwrapKey().map(key -> key.location()))
                .flatMap(VillagerProfessionAssignment::professionIdForPoiId)
                .flatMap(VillagerProfessionAssignment::vanillaProfession);
    }

    public static boolean isCurrentJob(Villager villager, ServerLevel level, BlockPos poiPos, VillagerProfession profession) {
        return villager.getBrain().getMemory(MemoryModuleType.JOB_SITE)
                .filter(job -> job.dimension().equals(level.dimension()) && job.pos().equals(poiPos))
                .filter(job -> villager.getVillagerData().getProfession().equals(profession))
                .isPresent();
    }

    public static boolean assign(ServerLevel level, Villager villager, BlockPos poiPos, VillagerProfession profession) {
        PoiManager poiManager = level.getPoiManager();
        if (professionAt(level, poiPos).filter(profession::equals).isEmpty()) {
            return false;
        }
        Optional<GlobalPos> oldJob = villager.getBrain().getMemory(MemoryModuleType.JOB_SITE);
        if (isCurrentJob(villager, level, poiPos, profession)) {
            return true;
        }
        villager.releasePoi(MemoryModuleType.JOB_SITE);
        Optional<BlockPos> claimed = poiManager.take(
                poiType -> profession.heldJobSite().test(poiType),
                (poiType, position) -> position.equals(poiPos), poiPos, 1
        );
        if (claimed.isEmpty()) {
            restoreJob(level, villager, oldJob);
            return false;
        }
        villager.getBrain().setMemory(MemoryModuleType.JOB_SITE, GlobalPos.of(level.dimension(), poiPos));
        villager.setVillagerData(villager.getVillagerData().setProfession(profession).setLevel(1));
        villager.setVillagerXp(0);
        villager.setOffers(new MerchantOffers());
        villager.refreshBrain(level);
        return true;
    }

    private static void restoreJob(ServerLevel level, Villager villager, Optional<GlobalPos> oldJob) {
        oldJob.filter(job -> job.dimension().equals(level.dimension())).ifPresent(job -> {
            Optional<BlockPos> restored = level.getPoiManager().take(
                    poiType -> true,
                    (poiType, position) -> position.equals(job.pos()), job.pos(), 1
            );
            restored.ifPresent(pos -> villager.getBrain().setMemory(MemoryModuleType.JOB_SITE, job));
        });
    }

    public static boolean restoreJob(ServerLevel level, Villager villager, GlobalPos job) {
        if (!job.dimension().equals(level.dimension())) return false;
        Optional<BlockPos> restored = level.getPoiManager().take(poiType -> true,
                (poiType, position) -> position.equals(job.pos()), job.pos(), 1);
        restored.ifPresent(pos -> villager.getBrain().setMemory(MemoryModuleType.JOB_SITE, job));
        return restored.isPresent();
    }
}
