package com.xdp.utils;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.Instant;

public class DateTimeUtils {

    public static final String FORMAT = "yyyy-MM-dd'T'HH:mm:ssZ";
    public static final String FORMAT_2 = "yyyy-MM-dd HH:mm:ss";
    public static final String FORMAT_3 = "yyyy/MM/dd";
    public static final String FORMAT_4 = "dd/MM/yyyy";
    public static final String FORMAT_5 = "HH:mm:ss dd/MM/yyyy";

    public static String formatDate(Instant date, String pattern) {
        DateFormat dateFormat = new SimpleDateFormat(pattern);
        return dateFormat.format(date);
    }

    public static String getDateTimeNow() {
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern(DateTimeUtils.FORMAT_5);
        return LocalDateTime.now().format(dateTimeFormatter);
    }
}
