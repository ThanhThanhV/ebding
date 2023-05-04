package com.xdp.utils.enums;

import lombok.Getter;

import java.util.Objects;

@Getter
public enum NoticeFuncCodeEnum {
//    DRAFT("Draft"), // Trình phê duyệt các Tổ triển khai
//    SIGNING("InProgress"), // Thẩm định dự toán
//    APPROVED("Completed"), // Soạn thảo HSMT/HSYC
//    REJECTED("Rejected"), // Thẩm định HSMT
//    CANCELED("Canceled"), // Trình phê duyệt KHLCNT
//    RETURNED("Returned"), // Phê duyệt KHLCNT
//    RETURNED("Returned"), // Đăng báo
//    RETURNED("Returned"), // Gửi công văn
//    RETURNED("Returned"), // Đánh giá HSDT
//    RETURNED("Returned"), // Phê duyệt KHLCNT
    RETURNED("Returned"); // Phê duyệt kết quả LCNT

    private final String value;
    NoticeFuncCodeEnum(String value){
        this.value = value;
    }

    public static NoticeFuncCodeEnum of(String value) {
        for(NoticeFuncCodeEnum s : values()){
            if (Objects.equals(s.getValue(), value)) {
                return s;
            }
        }
        return null;
    }
}
