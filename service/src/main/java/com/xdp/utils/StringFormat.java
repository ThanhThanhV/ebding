package com.xdp.utils;

import camundajar.impl.scala.Int;
import org.apache.commons.lang.RandomStringUtils;
import org.springframework.beans.factory.annotation.Value;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class StringFormat {
    @Value("${nspace.debugMode:false}")
    public static Boolean debugMode;

    public static boolean isHttpOrHttpsUrl(String url) {
        return url.matches("^(http|https|ftp)://.*$");
    }

    public static String generateSecurePassword() {

        // generate a string of upper case letters having length 2
        String upperCaseStr = RandomStringUtils.random(2, 65, 90, true, true);

        // generate a string of lower case letters having length 2
        String lowerCaseStr = RandomStringUtils.random(2, 97, 122, true, true);

        // generate a string of numeric letters having length 2
        String numbersStr = RandomStringUtils.randomNumeric(2);

        // generate a string of special chars having length 2
        String specialCharStr = RandomStringUtils.random(2, 33, 47, false, false);

        // generate a string of alphanumeric letters having length 2
        String totalCharsStr = RandomStringUtils.randomAlphanumeric(2);

        // concatenate all the strings into a single one
        String demoPassword = upperCaseStr.concat(lowerCaseStr)
                .concat(numbersStr)
                .concat(specialCharStr)
                .concat(totalCharsStr);

        // create a list of Char that stores all the characters, numbers and special characters
        List<Character> listOfChar = demoPassword.chars()
                .mapToObj(data -> (char) data)
                .collect(Collectors.toList());

        // use shuffle() method of the Collections to shuffle the list elements
        Collections.shuffle(listOfChar);

        //generate a random string(secure password) by using list stream() method and collect() method
        String password = listOfChar.stream()
                .collect(StringBuilder::new, StringBuilder::append, StringBuilder::append)
                .toString();

        // return RandomStringGenerator password to the main() method
        return password;
    }

    public static String randomPassword() {
        if (debugMode) return "123456";
        else return generateSecurePassword();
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

    public static String cleanSpace(String str) {
        if (str == null) return null;
        return str.replaceAll("\\s+", "_");
    }
}
