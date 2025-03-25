package com.xdp.utils.constant;

import lombok.Getter;

@Getter
public enum Currency {
    VND((short) 1),
    USD((short) 2);

    private final short code;

    Currency(short code) {
        this.code = code;
    }


    public static Currency fromCodeToValue(short code) {
        for (Currency currency : Currency.values()) {
            if (currency.getCode() == code) {
                return currency;
            }
        }
        throw new IllegalArgumentException("Unexpected code: " + code);
    }

    public static Short fromValueToCode(Currency value) {
        for (Currency currency : Currency.values()) {
            if (currency == value) {
                return currency.getCode();
            }
        }
        throw new IllegalArgumentException("Unexpected value: " + value);
    }
}
