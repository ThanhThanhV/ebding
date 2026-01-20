package com.xdp.utils;

import java.text.DecimalFormat;

public class NumberToVietnameseWords {
    public static String convert(long n) {
        if (n == 0) return "không";

        String[] levels = {"", "nghìn", "triệu", "tỷ"};
        String s = new DecimalFormat("###,###,###,###").format(n);
        String[] parts = s.split(",");
        StringBuilder result = new StringBuilder();

        int level = parts.length;
        for (String part : parts) {
            int num = Integer.parseInt(part);
            if (num != 0) {
                result.append(readThree(num)).append(" ").append(levels[level - 1]).append(" ");
            }
            level--;
        }
        return result.toString().trim().replaceAll("\\s+", " ");
    }

    private static String readThree(int n) {
        int hundred = n / 100;
        int ten = (n % 100) / 10;
        int one = n % 10;

        StringBuilder sb = new StringBuilder();

        if (hundred > 0) {
            sb.append(units[hundred]).append(" trăm ");
            if (ten == 0 && one != 0) sb.append("lẻ ");
        }

        if (ten > 1) {
            sb.append(units[ten]).append(" mươi ");
            if (one == 1) sb.append("mốt");
            else if (one == 5) sb.append("lăm");
            else if (one != 0) sb.append(units[one]);
        } else if (ten == 1) {
            sb.append("mười ");
            if (one == 5) sb.append("lăm");
            else if (one != 0) sb.append(units[one]);
        } else if (ten == 0 && one != 0) {
            sb.append(units[one]);
        }

        return sb.toString().trim();
    }
    private static final String[] units = {
            "", "một", "hai", "ba", "bốn", "năm",
            "sáu", "bảy", "tám", "chín"
    };
}
