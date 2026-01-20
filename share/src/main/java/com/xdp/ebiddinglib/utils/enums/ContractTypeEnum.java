package com.xdp.ebiddinglib.utils.enums;

import lombok.Getter;
import org.springframework.context.MessageSource;

import java.util.HashMap;
import java.util.Locale;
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

    public static String getDisplayValcueByCode(String code, MessageSource messageSource) {
        try {
            ContractTypeEnum enumValue = ContractTypeEnum.valueOf(code);
            return messageSource.getMessage(enumValue.getValue(), null, Locale.forLanguageTag("vi"));
        } catch (IllegalArgumentException e) {
            return code; // Trả về code gốc nếu không tìm thấy enum
        }
    }

    // Overload với locale tùy chỉnh
    public static String getDisplayValueByCode(String code, MessageSource messageSource, Locale locale) {
        try {
            ContractTypeEnum enumValue = ContractTypeEnum.valueOf(code);
            return messageSource.getMessage(enumValue.getValue(), null, locale);
        } catch (IllegalArgumentException e) {
            return code; // Trả về code gốc nếu không tìm thấy enum
        }
    }
}