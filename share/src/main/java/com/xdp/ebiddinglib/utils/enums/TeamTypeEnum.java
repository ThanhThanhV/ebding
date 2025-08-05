package com.xdp.ebiddinglib.utils.enums;

import lombok.Getter;
import org.springframework.context.MessageSource;

import java.util.HashMap;
import java.util.Locale;
import java.util.stream.Stream;

@Getter
public enum TeamTypeEnum {
    TEAM_TYPE_WRITE_HSMT("team_type_write_hsmt"),
    TEAM_TYPE_WRITE_HSYC("team_type_write_hsyc"),
    TEAM_TYPE_EXPERTISE_ESTIMATES("team_type_expertise_estimates"),
    TEAM_TYPE_EXPERTISE_HSMT("team_type_expertise_hsmt"),
    TEAM_TYPE_EXPERT("team_type_expert"),
    TEAM_TYPE_NEGOTIATE("team_type_negotiate"),
    TEAM_TYPE_EXPERT_LCNT_RESULT("team_type_expert_lcnt_result"),
    PURCHASING_DEPARTMENT("purchasing_department"),
    TEAM_APPRAISAL("team_appraisal");

    private final String value;

    TeamTypeEnum(String value) {
        this.value = value;
    }

    public static Stream<TeamTypeEnum> stream() {
        return Stream.of(TeamTypeEnum.values());
    }

    public static HashMap<String, String> getList() {
        HashMap<String, String> res = new HashMap<>();
        for (TeamTypeEnum s : values()) {
            res.put(s.name(), s.getValue());
        }
        return res;
    }

    public static String getDisplayValcueByCode(String code, MessageSource messageSource) {
        try {
            TeamTypeEnum teamTypeEnum = TeamTypeEnum.valueOf(code);
            return messageSource.getMessage(teamTypeEnum.getValue(), null, Locale.forLanguageTag("vi"));
        } catch (IllegalArgumentException e) {
            return code; // Trả về code gốc nếu không tìm thấy enum
        }
    }
}
