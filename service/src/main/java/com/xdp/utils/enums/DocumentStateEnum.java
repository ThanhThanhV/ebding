package com.xdp.utils.enums;

import lombok.Getter;

import java.util.Objects;

@Getter
public enum DocumentStateEnum {
    INIT(1), // tạo mơi
    PENDING(2), // đang xử lý
    APPROVED(3), // hoàn thành
    RECALL(4), // thu hồi
    PUBLISH(5), // ban hanh
    ARCHIVED(6), // lưu trữ
    CANCEL(7), // hủy bỏ
    DELETE(8), // xóa
    ERROR(9), // lỗi
    RETURNED(10), // trả lại
    REJECTED(11); // từ chối



    private final Integer value;
    DocumentStateEnum(Integer value){
        this.value = value;
    }

    public static DocumentStateEnum of(Integer value) {
        for(DocumentStateEnum s : values()){
            if (Objects.equals(s.getValue(), value)) {
                return s;
            }
        }
        return null;
    }
}
