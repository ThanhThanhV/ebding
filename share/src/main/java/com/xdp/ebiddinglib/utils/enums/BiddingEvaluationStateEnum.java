package com.xdp.ebiddinglib.utils.enums;

import lombok.Getter;

import java.util.HashMap;
import java.util.stream.Stream;

@Getter
public enum BiddingEvaluationStateEnum {
    NEW("NEW"),
    NOT_EVALUATED("NOT_EVALUATED"),
    EVALUATED("EVALUATED"),;

    private final String value;

    BiddingEvaluationStateEnum(String value){
        this.value = value;
    }

    public static Stream<BiddingEvaluationStateEnum> stream() {
        return Stream.of(BiddingEvaluationStateEnum.values());
    }

    public static HashMap<String, String> getList() {
        HashMap<String, String> res = new HashMap<>();
        for(BiddingEvaluationStateEnum s : values()){
            res.put(s.name(), s.getValue());
        }
        return res;
    }
}
