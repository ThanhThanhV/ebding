package com.xdp.utils;

public class StringFormat {
    public static boolean isHttpOrHttpsUrl(String url) {
        return url.matches("^(http|https|ftp)://.*$");
    }

    public static String randomPassword() {
        return "123456";
    }
}
