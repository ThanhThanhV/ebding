package com.xdp.utils;

import com.xdp.lib.utils.Loggable;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class DateFormatter implements Loggable {
    public static Date formatDate(String dateTime) throws ParseException {
        String pattern = "yyyy-MM-dd'T'HH:mm:ss";
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(pattern);
        return simpleDateFormat.parse(dateTime);
    }
}
