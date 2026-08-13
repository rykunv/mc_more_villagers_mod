package com.rykunv.mc_more_villagers_mod;

import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BedAssignmentFeedbackTest {
    @Test
    void describesAnAssignedBedForTheHotbarAndDiagnosticLog() {
        BedAssignmentFeedback feedback = BedAssignmentFeedback.assigned(new BlockPos(12, 64, -8));

        assertEquals("Кровать назначена", feedback.hotbarMessage());
        assertEquals("Кровать назначена: x=12, y=64, z=-8.", feedback.detailedMessage());
    }

    @Test
    void describesARejectedOccupiedBed() {
        BedAssignmentFeedback feedback = BedAssignmentFeedback.bedUnavailable(new BlockPos(12, 64, -8));

        assertEquals("Эта кровать сейчас занята", feedback.hotbarMessage());
        assertEquals("Кровать занята, но её владельца не удалось безопасно найти: x=12, y=64, z=-8.", feedback.detailedMessage());
        assertEquals(true, feedback.isError());
    }

    @Test
    void explainsThatTheSelectedTargetIsAlreadyAssignedWithoutAnError() {
        BedAssignmentFeedback feedback = BedAssignmentFeedback.alreadyAssigned("Кровать");

        assertEquals("Эта кровать уже назначена", feedback.hotbarMessage());
        assertEquals(false, feedback.isError());
    }
}
