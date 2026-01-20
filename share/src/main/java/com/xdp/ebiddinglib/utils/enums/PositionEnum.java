package com.xdp.ebiddinglib.utils.enums;

import lombok.Getter;

import java.util.HashMap;
import java.util.List;
import java.util.stream.Stream;

@Getter
public enum PositionEnum {
    TEAM_LEADER("1", "Tổ trưởng"),
    DEPUTY_LEADER("2", "Tổ phó"),
    TEAM_MEMBER("3", "Tổ viên");

    private final String code;
    private final String name;

    PositionEnum(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public static Stream<PositionEnum> stream() {
        return Stream.of(PositionEnum.values());
    }

    public static HashMap<String, String> getList() {
        HashMap<String, String> res = new HashMap<>();
        for (PositionEnum position : values()) {
            res.put(position.getCode(), position.getName());
        }
        return res;
    }

    public static HashMap<String, String> getListByName() {
        HashMap<String, String> res = new HashMap<>();
        for (PositionEnum position : values()) {
            res.put(position.name(), position.getName());
        }
        return res;
    }

    public static String getDisplayNameByCode(String code) {
        if (code == null || code.isEmpty()) {
            return null;
        }
        try {
            for (PositionEnum position : values()) {
                if (position.getCode().equals(code)) {
                    return position.getName();
                }
            }
            return code; // Trả về code gốc nếu không tìm thấy
        } catch (Exception e) {
            return code;
        }
    }

    public static String getDisplayNameByEnumName(String enumName) {
        try {
            PositionEnum positionEnum = PositionEnum.valueOf(enumName);
            return positionEnum.getName();
        } catch (IllegalArgumentException e) {
            return enumName; // Trả về enum name gốc nếu không tìm thấy
        }
    }

    public static PositionEnum getByCode(String code) {
        for (PositionEnum position : values()) {
            if (position.getCode().equals(code)) {
                return position;
            }
        }
        return null;
    }

    public static List<PositionEnum> getLeadershipPositions() {
        return List.of(TEAM_LEADER, DEPUTY_LEADER);
    }
}