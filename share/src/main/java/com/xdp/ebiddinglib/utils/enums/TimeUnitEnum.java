package com.xdp.ebiddinglib.utils.enums;

import lombok.Getter;

import java.util.HashMap;
import java.util.stream.Stream;

@Getter
public enum TimeUnitEnum {
    TIME_UNIT_SECOND("second"),
    TIME_UNIT_MINUTE("minute"),
    TIME_UNIT_HOUR("hour"),
    TIME_UNIT_DAY("day"),
    TIME_UNIT_WEEK("week"),
    TIME_UNIT_MONTH("month"),
    TIME_UNIT_QUARTER("quarter"),
    TIME_UNIT_YEAR("year");

    private final String value;

    TimeUnitEnum(String value){
        this.value = value;
    }

    public static Stream<TimeUnitEnum> stream() {
        return Stream.of(TimeUnitEnum.values());
    }

    public static HashMap<String, String> getList() {
        HashMap<String, String> res = new HashMap<>();
        for(TimeUnitEnum s : values()){
            res.put(s.name(), s.getValue());
        }
        return res;
    }
}
