package com.xdp.utils.constant;

import lombok.Getter;

@Getter
public enum State {
    REJECT("REJECT"),              // Từ chối
    EVALUATION("EVALUATION"),      // Đang đánh giá hồ sơ
    AWAITING_APPROVAL("AWAITING_APPROVAL"),  // Đợi phê duyệt
    APPROVED("APPROVED");// Đã phê duyệt

    private final String code;

    State(String code) {
        this.code = code;
    }

    public static State fromCodeToValue(String code) {
        for (State state : State.values()) {
            if (state.getCode().equalsIgnoreCase(code)) {
                return state;
            }
        }
        throw new IllegalArgumentException("Unexpected code: " + code);
    }

    public static String fromValueToCode(State value) {
        for (State state : State.values()) {
            if (state == value) {
                return state.getCode();
            }
        }
        throw new IllegalArgumentException("Unexpected value: " + value);
    }
}
