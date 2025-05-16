package com.xdp.ebiddinglib.utils.enums;

import lombok.Getter;

@Getter
public enum BiddingEvaluationStateEnum {
    REJECT("REJECT"),              // Từ chối
    AWAITING_EVALUATION("AWAITING_EVALUATION"),      // Đang đánh giá hồ sơ
    AWAITING_APPROVAL("AWAITING_APPROVAL"),  // Đợi phê duyệt
    APPROVED("APPROVED");          // Đã phê duyệt

    private final String code;

    BiddingEvaluationStateEnum(String code) {
        this.code = code;
    }

    public static BiddingEvaluationStateEnum fromCodeToValue(String code) {
        for (BiddingEvaluationStateEnum state : BiddingEvaluationStateEnum.values()) {
            if (state.getCode().equalsIgnoreCase(code)) {
                return state;
            }
        }
        throw new IllegalArgumentException("Unexpected code: " + code);
    }

    public static String fromValueToCode(BiddingEvaluationStateEnum value) {
        if (value != null) {
            return value.getCode();
        }
        throw new IllegalArgumentException("Value cannot be null");
    }
}
