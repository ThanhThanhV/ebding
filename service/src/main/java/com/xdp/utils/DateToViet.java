package com.xdp.utils;

import com.xdp.lib.exceptions.BusinessException;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class DateToViet {

    public static String formatDate(Date date, String type){
        if (type.equals("DATE")){
            return dateToString(date);
        } else if (type.equals("MONTH")) {
            return monthToString(date);
        } else if (type.equals("MINUTE")) {
            return minuteToString(date);
        }
        else return "";
    }

    public static String dateToString(Date date) {
        SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");

        List<String> cutDate = List.of(String.valueOf(formatter.format(date)).split("-"));
        return "Ngày " + cutDate.get(0) + " tháng " + cutDate.get(1) + " năm " + cutDate.get(2) ;
    }

    public static String monthToString(Date date) {
        SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");

        List<String> cutDate = List.of(String.valueOf(formatter.format(date)).split("-"));
        return  "Tháng " + cutDate.get(1) + "/" + cutDate.get(2) ;
    }

    public static String minuteToString(Date date) {
        SimpleDateFormat formatter = new SimpleDateFormat("hh-mm-dd-MM-yyyy");

        List<String> cutDate = List.of(String.valueOf(formatter.format(date)).split("-"));
        return cutDate.get(0)+ " giờ " + cutDate.get(1) + " phút, " + " ngày " + cutDate.get(2) + " tháng " + cutDate.get(3) + " năm " + cutDate.get(4) ;
    }
}
