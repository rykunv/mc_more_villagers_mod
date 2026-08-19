package com.rykunv.mc_more_villagers_mod;

/** Priority of one shepherd's next useful job. */
public enum McShepherdWorkAction {
    SHEAR, BREED, NONE;

    static McShepherdWorkAction choose(boolean hasShearableSheep, boolean canBreed, boolean hasShears, boolean hasWheat) {
        if (hasShearableSheep && hasShears) return SHEAR;
        if (canBreed && hasWheat) return BREED;
        return NONE;
    }
}
