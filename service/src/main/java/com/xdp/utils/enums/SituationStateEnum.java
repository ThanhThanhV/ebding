package com.xdp.utils.enums;

import lombok.Getter;

import java.util.List;
import java.util.Objects;

@Getter
public enum SituationStateEnum {
    REQUEST("REQUEST"),
    FEED_BACK("FEED_BACK"),
    CONFIRMED("CONFIRMED"),
    EVALUATING("EVALUATING");

    private final String value;
    SituationStateEnum(String value){
        this.value = value;
    }

    public static List<String> getFeedBack() {
        return List.of(FEED_BACK.getValue(), CONFIRMED.getValue(), EVALUATING.getValue());
    }

    public static SituationStateEnum of(String value) {
        for(SituationStateEnum s : values()){
            if (Objects.equals(s.getValue(), value)) {
                return s;
            }
        }
        return null;
    }
}
