package com.rykunv.mc_more_villagers_mod;

import java.util.Set;

public record McItemValue(int milliEmeralds, McItemValueCategory category,
                          McItemTradeStatus tradeStatus, Set<String> buyerProfessions) {
    public McItemValue {
        if (milliEmeralds < 0) {
            throw new IllegalArgumentException("Стоимость не может быть отрицательной");
        }
        buyerProfessions = Set.copyOf(buyerProfessions);
    }
}
