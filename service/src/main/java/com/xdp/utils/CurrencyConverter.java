package com.xdp.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class CurrencyConverter {
    private static final Map<String, Map<String, BigDecimal>> exchangeRates = new HashMap<>();

    static {
        initExchangeRates();
    }

    private static void initExchangeRates() {
        Map<String, BigDecimal> vndRates = new HashMap<>();
        vndRates.put("USD", new BigDecimal("0.00004"));  // 1 VND ≈ 0.00004 USD
        vndRates.put("EURO", new BigDecimal("0.000037")); // 1 VND ≈ 0.000037 EUR

        Map<String, BigDecimal> usdRates = new HashMap<>();
        usdRates.put("VND", new BigDecimal("25000")); // 1 USD ≈ 25,000 VND
        usdRates.put("EURO", new BigDecimal("0.92"));  // 1 USD ≈ 0.92 EUR

        Map<String, BigDecimal> eurRates = new HashMap<>();
        eurRates.put("VND", new BigDecimal("27000")); // 1 EUR ≈ 27,000 VND
        eurRates.put("USD", new BigDecimal("1.09"));  // 1 EUR ≈ 1.09 USD

        exchangeRates.put("VND", vndRates);
        exchangeRates.put("USD", usdRates);
        exchangeRates.put("EURO", eurRates);
    }

    public static BigDecimal convertCurrency(BigDecimal amount, String fromCurrency, String toCurrency) {
        if (Objects.isNull(amount) || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        if (fromCurrency.equals(toCurrency)) {
            return amount;
        }
        Map<String, BigDecimal> rates = exchangeRates.get(fromCurrency);
        if (rates != null && rates.containsKey(toCurrency)) {
            return amount.multiply(rates.get(toCurrency)).setScale(2, RoundingMode.HALF_UP);
        }
        return BigDecimal.ZERO;
    }
}
