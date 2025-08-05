package com.xdp.utils.constant;

import lombok.Getter;

@Getter
public enum CommonState {
    REJECT("REJECT"),              // Từ chối
    INIT("INIT"),      // Tạo mới
    AWAITING_APPROVAL("AWAITING_APPROVAL"),  // Đợi phê duyệt
    PENDING("PENDING"),  // Đang xử lý
    APPROVED("APPROVED"),// Đã phê duyệt
    COMPLTED("COMPLETED"),  // Hoàn thành
    CANCELED("CANCELED");    // Tạo mới

    private final String code;

    CommonState(String code) {
        this.code = code;
    }

    public static CommonState fromCodeToValue(String code) {
        for (CommonState state : CommonState.values()) {
            if (state.getCode().equalsIgnoreCase(code)) {
                return state;
            }
        }
        throw new IllegalArgumentException("Unexpected code: " + code);
    }

    public static String fromValueToCode(CommonState value) {
        for (CommonState state : CommonState.values()) {
            if (state == value) {
                return state.getCode();
            }
        }
        throw new IllegalArgumentException("Unexpected value: " + value);
    }
}
