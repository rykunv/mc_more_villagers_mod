package com.rykunv.mc_more_villagers_mod;

import java.util.UUID;

/** One in-progress shepherd job. It is intentionally transient and is safely restarted after a reload. */
public record McShepherdWorkState(Phase phase, UUID firstSheep, UUID secondSheep, long completesAtGameTime) {
    public enum Phase {
        SHEAR_WALK,
        SHEAR_WAIT,
        BREED_FIRST_WALK,
        BREED_FIRST_WAIT,
        BREED_SECOND_WALK,
        BREED_SECOND_WAIT;

        public boolean isWaiting() {
            return this == SHEAR_WAIT || this == BREED_FIRST_WAIT || this == BREED_SECOND_WAIT;
        }

        public boolean isShearing() {
            return this == SHEAR_WALK || this == SHEAR_WAIT;
        }
    }

    public static Phase nextAfterCompletion(Phase phase) {
        return switch (phase) {
            case BREED_FIRST_WAIT -> Phase.BREED_SECOND_WALK;
            case SHEAR_WAIT, BREED_SECOND_WAIT -> null;
            default -> throw new IllegalArgumentException("Завершить можно только этап ожидания пастуха");
        };
    }
}
