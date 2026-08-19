package com.rykunv.mc_more_villagers_mod;

import java.util.List;
import java.util.Map;

/** Pure selection rule for a farmer's first crop. */
public final class McFarmerCropChoice {
    public enum Kind { WHEAT, CARROT, POTATO, BEETROOT }

    private static final List<Kind> ORDER = List.of(Kind.WHEAT, Kind.CARROT, Kind.POTATO, Kind.BEETROOT);

    private McFarmerCropChoice() { }

    public static Kind choose(Map<Kind, Integer> amounts, int fallbackIndex) {
        Kind best = null;
        int bestAmount = 0;
        for (Kind kind : ORDER) {
            int amount = Math.max(0, amounts.getOrDefault(kind, 0));
            if (amount > bestAmount) {
                best = kind;
                bestAmount = amount;
            }
        }
        return best != null ? best : ORDER.get(Math.floorMod(fallbackIndex, ORDER.size()));
    }
}
