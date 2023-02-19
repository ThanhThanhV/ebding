package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum BpVendorStateEnum {
    DRAFT("Draft"),
    REGISTRY("Registry"), // đăng ký quan tâm
    PENDING("Pending"), // đã chấp nhận, nhưng chưa có tài khoản
    CONFIRMED("Confirmed"), // đã chấp nhận và có tài khoản, đang nộp hồ sơ
    CANCELED("Canceled"), // hủy
    RETURNED("Returned"), // trả lại, bổ sung
    REJECTED("Rejected"), // từ chối
    SUBMIT_BRIEF("SubmitBrief"), // đã nộp hồ sơ
    COMPLETED("Completed"); // hoàn thành

    private final String value;
    BpVendorStateEnum(String value){
        this.value = value;
    }
}
