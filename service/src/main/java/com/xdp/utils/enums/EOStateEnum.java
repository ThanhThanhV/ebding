package com.xdp.utils.enums;

import lombok.Getter;

import java.util.Objects;

@Getter
public enum EOStateEnum {
    DRAFT("Draft"), // thu hồi, trình lại
    SIGNING("InProgress"), // đang xử lý
    APPROVED("Completed"), // ký hoàn thành
    REJECTED("Rejected"), // trả , từ chối
    CANCELED("Canceled"), // thu hồi
    RETURNED("Returned"), // trả lại để chỉnh sửa
    PUBLISH("Published"), // Đã ban hành EO
    RECALL("Recalled"), // Đã thu hồi EO
    DELETE("Delete"); // Đã xóa EO

    private final String value;
    EOStateEnum(String value){
        this.value = value;
    }

    public static EOStateEnum of(String value) {
        for(EOStateEnum s : values()){
            if (Objects.equals(s.getValue(), value)) {
                return s;
            }
        }
        return null;
    }
}
