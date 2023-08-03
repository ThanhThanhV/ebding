package com.xdp.utils;

import com.xdp.lib.utils.Loggable;
import org.apache.commons.lang.StringUtils;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class DateFormatter implements Loggable {
    public static Date formatDate(String dateTime) throws ParseException {
        if(StringUtils.isEmpty(dateTime)){
            return null;
        }
        String pattern = "yyyy-MM-dd'T'HH:mm:ss";
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(pattern);
        return simpleDateFormat.parse(dateTime);
    }

    public static String toFormat(Date dateTime, String pattern) {
        if (dateTime == null) return "";
        DateFormat dateFormat = new SimpleDateFormat(pattern);
        return dateFormat.format(dateTime);
    }
}
