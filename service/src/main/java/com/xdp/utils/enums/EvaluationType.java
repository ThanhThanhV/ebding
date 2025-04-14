package com.xdp.utils.enums;

import lombok.Getter;

import java.util.Objects;

/**
 * Loại tiêu chí đánh giá
 * */
@Getter
public enum EvaluationType {
    BID_PACKAGE((short) 0),// Gói thầu
    SUPPLIER_PRE_QUALIFICATION((short) 1),// Sơ tuyển nhà cung câp
    SUPPLIER_DURING_CONTRACT((short) 2),// Đánh giá nhà cung cấp trong quá trình thực hiện hợp đồng
    SUPPLIER_AFTER_ACCEPTANCE((short) 3); // Đánh giá nhà cung cấp khi nghiệm thu hợp đồng


    private final Short code;

    EvaluationType(Short code) {
        this.code = code;
    }


    public static EvaluationType fromCodeToValue(Short code) {
        for (EvaluationType type : EvaluationType.values()) {
            if (Objects.equals(type.getCode(), code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unexpected code: " + code);
    }

    public static Short fromValueToCode(EvaluationType value) {
        for (EvaluationType type : EvaluationType.values()) {
            if (type == value) {
                return type.getCode();
            }
        }
        throw new IllegalArgumentException("Unexpected value: " + value);
    }
}