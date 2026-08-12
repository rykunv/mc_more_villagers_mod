package com.rykunv.mc_more_villagers_mod;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.npc.VillagerProfession;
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
}
