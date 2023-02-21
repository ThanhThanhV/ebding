package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum BpVendorStateEnum {
    DRAFT("DRAFT"),
    REGISTRY("REGISTRY"), // đăng ký quan tâm
    PENDING("PENDING"), // đã chấp nhận, nhưng chưa có tài khoản
    CONFIRMED("CONFIRMED"), // đã chấp nhận và có tài khoản, đang nộp hồ sơ
    CANCELED("CANCELED"), // hủy
    RETURNED("RETURNED"), // trả lại, bổ sung
    REJECTED("REJECTED"), // từ chối
    SUBMIT_BRIEF("SUBMIT_BRIEF"), // đã nộp hồ sơ
    COMPLETED("COMPLETED"); // hoàn thành

    private final String value;
    BpVendorStateEnum(String value){
        this.value = value;
    }
}
