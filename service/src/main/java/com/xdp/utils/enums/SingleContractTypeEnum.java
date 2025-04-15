package com.xdp.utils.enums;

import lombok.Getter;

//Loại hợp đồng

@Getter
public enum SingleContractTypeEnum {
    PRINCIPLE_CONTRACT("PRINCIPLE_CONTRACT"), //Nguyên tắc
    GENERAL_CONTRACT("GENERAL_CONTRACT"); //Chung

    private final String value;

    SingleContractTypeEnum(String value) {
        this.value = value;
    }

    public static SingleContractTypeEnum fromString(String value) {
        for (SingleContractTypeEnum type : SingleContractTypeEnum.values()) {
            if (type.value.equalsIgnoreCase(value)) {
                return type;
            }
        }
        return null;
    }


}
