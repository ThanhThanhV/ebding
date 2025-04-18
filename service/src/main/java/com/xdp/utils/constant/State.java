package com.xdp.utils.constant;

import lombok.Getter;

@Getter
public enum State {
    REJECT((short) 0),// từ chối
    PENDING((short) 1),// chờ phê duyệt
    APPROVED((short) 2),// Duyet
    CLARIFICATION((short) 3);// Yêu cầu làm rõ hồ sơ dự thầu


    private final short code;

    State(short code) {
        this.code = code;
    }


    public static State fromCodeToValue(short code) {
        for (State state : State.values()) {
            if (state.getCode() == code) {
                return state;
            }
        }
        throw new IllegalArgumentException("Unexpected code: " + code);
    }

    public static Short fromValueToCode(State value) {
        for (State state : State.values()) {
            if (state == value) {
                return state.getCode();
            }
        }
        throw new IllegalArgumentException("Unexpected value: " + value);
    }
}
