package com.rykunv.mc_more_villagers_mod;

/** A whole-number villager trade: a fixed item bundle for a fixed number of emeralds. */
public record McTradePrice(int bundleSize, int emeraldPrice) {
    public McTradePrice {
        if (bundleSize < 1) {
            throw new IllegalArgumentException("Размер партии должен быть не меньше 1");
        }
        if (emeraldPrice < 1) {
            throw new IllegalArgumentException("Цена партии должна быть не меньше 1 изумруда");
        }
    }

    public double emeraldsPerItem() {
        return (double) emeraldPrice / bundleSize;
    }
}
