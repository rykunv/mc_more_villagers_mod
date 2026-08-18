package com.rykunv.mc_more_villagers_mod;

/** Profession-specific rule that marks exact career-inventory quantities required for work. */
public interface McVillagerWorkReservePolicy {
    McVillagerWorkReserve reserve(McVillagerWorkReserveContext context);
}
