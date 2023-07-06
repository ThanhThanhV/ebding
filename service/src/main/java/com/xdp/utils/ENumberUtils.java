package com.xdp.utils;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

/**
 * class cho việc xử lý dữ liệu là số
 */
public class ENumberUtils {
    public static BigDecimal roundUp(int scale, final BigDecimal numb) {
        return numb.setScale(scale, RoundingMode.HALF_UP);
//        return numb.round(
//                new MathContext(
//                        numb.toBigInteger().toString().length(),
//                        RoundingMode.HALF_UP
//                )
//        );
    }
}
