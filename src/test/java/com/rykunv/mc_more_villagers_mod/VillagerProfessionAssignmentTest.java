package com.rykunv.mc_more_villagers_mod;

import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class VillagerProfessionAssignmentTest {
    @Test
    void mapsVanillaWorkplacePoiToProfession() {
        assertEquals(Optional.of("librarian"), VillagerProfessionAssignment.professionIdForPoiId(ResourceLocation.withDefaultNamespace("librarian")));
        assertEquals(Optional.of("farmer"), VillagerProfessionAssignment.professionIdForPoiId(ResourceLocation.withDefaultNamespace("farmer")));
        assertEquals(Optional.empty(), VillagerProfessionAssignment.professionIdForPoiId(ResourceLocation.withDefaultNamespace("home")));
    }
}
