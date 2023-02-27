package com.xdp.utils;

import java.text.SimpleDateFormat;
import java.util.*;

public class DateToViet {

    public static String formatDate(Date date, String type, String language) {
        if (type.equals("DATE")) {
            return dateToString(date, language);
        } else if (type.equals("MONTH")) {
            return monthToString(date, language);
        } else if (type.equals("MINUTE")) {
            return minuteToString(date, language);
        } else return "";
    }

    public static String dateToString(Date date, String language) {
        SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
        List<String> cutDate = List.of(formatter.format(date).split("-"));
        if (language.equals("vi")) {
            return "ngày " + cutDate.get(0) + " tháng " + cutDate.get(1) + " năm " + cutDate.get(2);
        } else if (language.equals("en")) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy");
            return convertFullMonth(sdf.format(dateToCalendar(date).getTime()) + " (Vietnam time)");
        } else {
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy");
            return convertFullMonth(sdf.format(dateToCalendar(date).getTime()) + " (Vietnam time)");
        }

    }

    public static String monthToString(Date date, String language) {
        SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
        List<String> cutDate = List.of(formatter.format(date).split("-"));
        if (language.equals("vi")) {
            return " tháng " + cutDate.get(1) + " năm " + cutDate.get(2);
        } else if (language.equals("en")) {
            SimpleDateFormat sdf = new SimpleDateFormat("MMM yyyy");
            return convertFullMonth(sdf.format(dateToCalendar(date).getTime()) + " (Vietnam time)");
        } else {
            SimpleDateFormat sdf = new SimpleDateFormat("MMM yyyy");
            return convertFullMonth(sdf.format(dateToCalendar(date).getTime()) + " (Vietnam time)");
        }

    }

    public static String minuteToString(Date date, String language) {
        SimpleDateFormat formatter = new SimpleDateFormat("hh-mm-dd-MM-yyyy");
        List<String> cutDate = List.of(formatter.format(date).split("-"));
        if (language.equals("vi")) {
            return cutDate.get(0) + " giờ " + cutDate.get(1) + " phút," +  " ngày " + cutDate.get(2) + " tháng " + cutDate.get(3) + " năm " + cutDate.get(4);
        } else if (language.equals("en")) {
            SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a dd MMM yyyy");
            return convertFullMonth(sdf.format(dateToCalendar(date).getTime()) + " (Vietnam time)");
        } else {
            SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a dd MMM yyyy");
            return convertFullMonth(sdf.format(dateToCalendar(date).getTime()) + " (Vietnam time)");
        }
    }

    public static Calendar dateToCalendar(Date date) {

        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        return calendar;

    }

    public static String convertFullMonth(String result) {
        String i;
        if (result.contains("Jan")) {
            i = result.replace("Jan", "January");
        } else if (result.contains("Feb")) {
            i = result.replace("Feb", "February");
        } else if (result.contains("Mar")) {
            i = result.replace("Mar", "March");
        } else if (result.contains("Apr")) {
            i = result.replace("Apr", "April");
        } else if (result.contains("May")) {
            i = result.replace("May", "May");
        } else if (result.contains("Jun")) {
            i = result.replace("Jun", "June");
        } else if (result.contains("Jul")) {
            i = result.replace("Jul", "July");
        } else if (result.contains("Aug")) {
            i = result.replace("Aug", "August");
        } else if (result.contains("Sep")) {
            i = result.replace("Sep", "September");
        } else if (result.contains("Oct")) {
            i = result.replace("Oct", "October");
        } else if (result.contains("Nov")) {
            i = result.replace("Nov", "November");
        } else {
            i = result.replace("Dec", "December");
        }
        return i;
    }

}
