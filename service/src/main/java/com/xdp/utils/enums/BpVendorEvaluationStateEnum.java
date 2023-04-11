package com.xdp.utils.enums;

import lombok.Getter;

import java.util.Objects;

@Getter
public enum BpVendorEvaluationStateEnum {
    NOT_YET("NOT_YET"), // chưa đánh giá
    IN_PROGRESS("IN_PROGRESS"), // đang đánh giá
    PASS_TECHNICAL("PASS_TECHNICAL"), // Xác nhận, đánh giá kỹ thuật thành công
    FAILED_TECHNICAL("FAILED_TECHNICAL"); // Hoàn tất đánh giá - không đạt

    private final String value;
    BpVendorEvaluationStateEnum(String value){
        this.value = value;
    }

    public static BpVendorEvaluationStateEnum of(String value) {
        for(BpVendorEvaluationStateEnum s : values()){
            if (Objects.equals(s.getValue(), value)) {
                return s;
            }
        }
        return null;
    }
}
