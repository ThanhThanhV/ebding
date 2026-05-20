package com.xdp.utils;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class DateToViet {

    private static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    private DateToViet() {
    }

    public static String formatDate(Instant date, String type, String language) {
        if (date == null || type == null) {
            return "";
        }

        return switch (type) {
            case "DATE" -> dateToString(date, language);
            case "MONTH" -> monthToString(date, language);
            case "MINUTE" -> minuteToString(date, language);
            default -> "";
        };
    }

    public static String dateToString(Instant date, String language) {
        if (date == null) {
            return "";
        }

        var zonedDateTime = date.atZone(VN_ZONE);

        if ("vi".equalsIgnoreCase(language)) {
            return DateTimeFormatter
                    .ofPattern("'ngày' dd 'tháng' MM 'năm' yyyy")
                    .withZone(VN_ZONE)
                    .format(date);
        }

        return DateTimeFormatter
                .ofPattern("dd MMMM yyyy", Locale.ENGLISH)
                .format(zonedDateTime) + " (Vietnam time)";
    }

    public static String monthToString(Instant date, String language) {
        if (date == null) {
            return "";
        }

        var zonedDateTime = date.atZone(VN_ZONE);

        if ("vi".equalsIgnoreCase(language)) {
            return DateTimeFormatter
                    .ofPattern("'tháng' MM 'năm' yyyy")
                    .withZone(VN_ZONE)
                    .format(date);
        }

        return DateTimeFormatter
                .ofPattern("MMMM yyyy", Locale.ENGLISH)
                .format(zonedDateTime) + " (Vietnam time)";
    }

    public static String minuteToString(Instant date, String language) {
        if (date == null) {
            return "";
        }

        var zonedDateTime = date.atZone(VN_ZONE);

        if ("vi".equalsIgnoreCase(language)) {
            return DateTimeFormatter
                    .ofPattern("HH 'giờ' mm 'phút, ngày' dd 'tháng' MM 'năm' yyyy")
                    .withZone(VN_ZONE)
                    .format(date);
        }

        return DateTimeFormatter
                .ofPattern("hh:mm a dd MMMM yyyy", Locale.ENGLISH)
                .format(zonedDateTime) + " (Vietnam time)";
    }
}