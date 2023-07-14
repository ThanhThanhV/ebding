package com.xdp.utils;

import camundajar.impl.scala.Int;
import org.apache.commons.lang.RandomStringUtils;
import org.springframework.beans.factory.annotation.Value;

import java.util.*;
import java.util.regex.Matcher;
import java.util.stream.Collectors;

import static com.xdp.lib.utils.Constants.PATTERN_URI;

public class StringFormat {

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

    public static String randomPassword(Boolean debugMode) {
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

    public static String mapperReplace(String temp, Map<String, Object> mapper) {
        StringBuffer buffer = new StringBuffer();
        if (temp != null && !temp.isEmpty()) {
            Matcher matcher = PATTERN_URI.matcher(temp);
            while (matcher.find()) {
                String name = matcher.group("name");
                if (mapper != null && mapper.containsKey(name)) {
                    Object value = mapper.get(name);
                    if (value == null) {
                        value = "";
                    }
                    matcher.appendReplacement(buffer, value.toString());
                } else {
                    matcher.appendReplacement(buffer, "N/A");
                }
            }
            matcher.appendTail(buffer);
        }
        return buffer.toString();
    }
}
