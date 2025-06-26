package com.xdp.ebiddinglib.utils.enums;

import lombok.Getter;

import java.util.HashMap;
import java.util.stream.Stream;

@Getter
public enum ContractTypeEnum {
    LUMP_SUM_CONTRACT("lump_sum_contract"),
    UNIT_RATE_CONTRACT("unit_rate_contract"),
    FIXED_PRICE_CONTRACT("fixed_price_contract"),
    FRAMEWORK_CONTRACT("framework_contract");

    private final String value;

    ContractTypeEnum(String value){
        this.value = value;
    }

    public static Stream<ContractTypeEnum> stream() {
        return Stream.of(ContractTypeEnum.values());
    }

    public static HashMap<String, String> getList() {
        HashMap<String, String> res = new HashMap<>();
        for(ContractTypeEnum s : values()){
            res.put(s.name(), s.getValue());
        }
        return res;
    }

    public static String fromValueOrNull(String value) {
        if (value == null) {
            return null;
        }
        for (ContractTypeEnum contractType : values()) {
            if (contractType.name().equals(value)) {
                return contractType.getValue();
            }
        }
        return null;
    }
}
