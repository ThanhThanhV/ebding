package com.xdp.utils.enums;

import lombok.Getter;

import java.util.Objects;

@Getter
public enum DocumentStateEnum {
    DRAFT("Draft"), // thu hồi, trình lại
    SIGNING("InProgress"), // đang xử lý
    APPROVED("Completed"), // ký hoàn thành
    REJECTED("Rejected"), // trả , từ chối
    CANCELED("Canceled"), // thu hồi
    RETURNED("Returned"); // trả lại để chỉnh sửa

    private final String value;
    DocumentStateEnum(String value){
        this.value = value;
    }

    public static DocumentStateEnum of(String value) {
        for(DocumentStateEnum s : values()){
            if (Objects.equals(s.getValue(), value)) {
                return s;
            }
        }
        return null;
    }
}
