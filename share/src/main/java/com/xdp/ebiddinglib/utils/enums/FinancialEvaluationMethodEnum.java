package com.xdp.ebiddinglib.utils.enums;

import lombok.Getter;

import java.util.HashMap;
import java.util.stream.Stream;

@Getter
public enum FinancialEvaluationMethodEnum {
    FINANCIAL_EM_CHEAPEST("financial_evaluation_method_cheapest"),
    FINANCIAL_EM_EVALUATION_COST("financial_evaluation_method_evaluation_cost"),
    FINANCIAL_EM_TOTAL_COST("financial_evaluation_method_total_cost");

    private final String value;

    FinancialEvaluationMethodEnum(String value){
        this.value = value;
    }

    public static Stream<FinancialEvaluationMethodEnum> stream() {
        return Stream.of(FinancialEvaluationMethodEnum.values());
    }

    public static HashMap<String, String> getList() {
        HashMap<String, String> res = new HashMap<>();
        for(FinancialEvaluationMethodEnum s : values()){
            res.put(s.name(), s.getValue());
        }
        return res;
    }
}
