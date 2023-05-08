package com.xdp.ebiddinglib.utils.enums;

import lombok.Getter;

import java.util.HashMap;
import java.util.stream.Stream;

@Getter
public enum TechnicalEvaluationMethodEnum {
    TECHNICAL_EM_MARK("technical_evaluation_method_mark"),
    TECHNICAL_EM_FIT("technical_evaluation_method_fit");

    private final String value;

    TechnicalEvaluationMethodEnum(String value){
        this.value = value;
    }

    public static Stream<TechnicalEvaluationMethodEnum> stream() {
        return Stream.of(TechnicalEvaluationMethodEnum.values());
    }

    public static HashMap<String, String> getList() {
        HashMap<String, String> res = new HashMap<>();
        for(TechnicalEvaluationMethodEnum s : values()){
            res.put(s.name(), s.getValue());
        }
        return res;
    }
}
