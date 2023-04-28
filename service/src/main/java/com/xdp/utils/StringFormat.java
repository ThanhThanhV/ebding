package com.xdp.utils;

import camundajar.impl.scala.Int;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class StringFormat {
    public static boolean isHttpOrHttpsUrl(String url) {
        return url.matches("^(http|https|ftp)://.*$");
    }

    public static String randomPassword() {
        return "123456";
    }

    public static List<String> parsToList(String strPartCodes, String regex) {
        if (strPartCodes == null) return new ArrayList<>();
        return Arrays.asList(strPartCodes.substring(1, strPartCodes.length() - 1).split(regex));
    }

    public static String convertToString(List<String> partCodes, String regex) {
        if (partCodes.size() == 0) return null;
//        return regex + String.join(regex, partCodes) + regex;
        return String.format("%s%s%s", regex, String.join(regex, partCodes), regex);
    }

    public static String converToString2(List<Integer> partCodes, String regex) {
        if (partCodes.size() == 0) return null;
//        return regex + String.join(regex, partCodes) + regex;
        return String.format("%s%s%s", regex, String.join(regex, partCodes.toString()), regex);
    }
}
