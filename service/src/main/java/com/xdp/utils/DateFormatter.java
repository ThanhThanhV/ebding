package com.xdp.utils;

import org.apache.commons.lang3.StringUtils;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class DateFormatter {

    private static final ZoneId ZONE_ID = ZoneId.of("Asia/Ho_Chi_Minh");

    private DateFormatter() {
    }

    public static Instant formatDate(String dateTime) {

        if (StringUtils.isBlank(dateTime)) {
            return null;
        }

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

        LocalDateTime localDateTime =
                LocalDateTime.parse(dateTime, formatter);

        return localDateTime
                .atZone(ZONE_ID)
                .toInstant();
    }

    public static String toFormat(Instant dateTime, String pattern) {

        if (dateTime == null) {
            return "";
        }

        return DateTimeFormatter.ofPattern(pattern)
                .withZone(ZONE_ID)
                .format(dateTime);
    }

    public static String formatDate(Instant instant, String pattern) {
        if (instant == null) {
            return null;
        }

        return DateTimeFormatter.ofPattern(pattern)
                .withZone(ZoneId.systemDefault())
                .format(instant);
    }
}