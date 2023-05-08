package com.xdp.ebiddinglib.utils.enums;

import lombok.Getter;

import java.util.HashMap;
import java.util.stream.Stream;

@Getter
public enum AuthorityLevelEnum {
    AUTHORITY_LEVEL_GENERAL_DIRECTOR("authority_level_general_director"),
    AUTHORITY_LEVEL_VICE_GENERAL_DIRECTOR("authority_level_vice_general_director"),
    AUTHORITY_LEVEL_GENERAL_ASSEMBLY("authority_level_general_assembly");

    private final String value;

    AuthorityLevelEnum(String value){
        this.value = value;
    }

    public static Stream<AuthorityLevelEnum> stream() {
        return Stream.of(AuthorityLevelEnum.values());
    }

    public static HashMap<String, String> getList() {
        HashMap<String, String> res = new HashMap<>();
        for(AuthorityLevelEnum s : values()){
            res.put(s.name(), s.getValue());
        }
        return res;
    }
}
