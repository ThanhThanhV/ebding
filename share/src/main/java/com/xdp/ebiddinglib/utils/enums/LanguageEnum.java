package com.xdp.ebiddinglib.utils.enums;

import lombok.Getter;

import java.util.HashMap;
import java.util.stream.Stream;

@Getter
public enum LanguageEnum {
    LANG_VIETNAME("language_vietname"),
    LANG_ENGLISH("language_english");

    private final String value;

    LanguageEnum(String value){
        this.value = value;
    }

    public static Stream<LanguageEnum> stream() {
        return Stream.of(LanguageEnum.values());
    }

    public static HashMap<String, String> getList() {
        HashMap<String, String> res = new HashMap<>();
        for(LanguageEnum s : values()){
            res.put(s.name(), s.getValue());
        }
        return res;
    }
}
