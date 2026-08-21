package com.rykunv.mc_more_villagers_mod;

/** Transient fisherman action; resets safely after a world reload. */
public record McFisherWorkState(Phase phase, long completesAtGameTime) {
    public enum Phase {
        WALKING(false), CASTING(true), WAITING(true), BITING(true), COOLDOWN(false);
        private final boolean usesRod;
        Phase(boolean usesRod) { this.usesRod = usesRod; }
        public boolean usesRod() { return usesRod; }
    }
}
