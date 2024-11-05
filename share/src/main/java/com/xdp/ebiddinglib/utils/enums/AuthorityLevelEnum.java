package com.xdp.ebiddinglib.utils.enums;

import lombok.Getter;

import java.util.HashMap;
import java.util.stream.Stream;

@Getter
public enum AuthorityLevelEnum {
    AUTHORITY_LEVEL_GENERAL_DIRECTOR("authority_level_general_director"),
    AUTHORITY_LEVEL_VICE_GENERAL_DIRECTOR("authority_level_vice_general_director"),
    AUTHORITY_LEVEL_GENERAL_ASSEMBLY("authority_level_general_assembly"),
    AUTHORITY_LEVEL_CORPORATION("authority_level_corporation"), // Tập đoàn
    AUTHORITY_LEVEL_MEMBERS_COUNCIL("authority_level_members_council"), // Hội đồng thành viên
    AUTHORITY_LEVEL_GENERAL_MANAGER("authority_level_general_manager"), // Tổng Giám đốc
    AUTHORITY_LEVEL_COLLEGE_OF_PETROLEUM("authority_level_college_of_petroleum"), // Trường Cao Đẳng Dầu khí
    AUTHORITY_LEVEL_PRIME_MINISTER("authority_level_prime_minister"), // Thủ tướng Chính phủ
    AUTHORITY_LEVEL_GOVERNMENT("authority_level_government"); // Chính phủ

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
