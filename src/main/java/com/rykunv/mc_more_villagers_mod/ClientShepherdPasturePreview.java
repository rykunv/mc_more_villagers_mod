package com.rykunv.mc_more_villagers_mod;

import java.util.Optional;

/** Client-side copy of the currently selected shepherd pasture. */
public final class ClientShepherdPasturePreview {
    private static Optional<McShepherdPasture> pasture = Optional.empty();
    private ClientShepherdPasturePreview() {}
    public static void update(Optional<McShepherdPasture> value) { pasture = value; }
    static Optional<McShepherdPasture> current() { return pasture; }
}
