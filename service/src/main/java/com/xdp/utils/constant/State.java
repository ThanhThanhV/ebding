package com.xdp.utils.constant;

import lombok.Getter;

@Getter
public enum State {
    REJECT("REJECT"), // từ chối
    PENDING("PENDING"), // chờ phê duyệt
    APPROVED("APPROVED"), // Duyệt
    CLARIFICATION("CLARIFICATION"); // Yêu cầu làm rõ hồ sơ dự thầu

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
