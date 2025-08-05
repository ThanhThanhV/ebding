package com.xdp.ebiddinglib.utils.enums;

import lombok.Getter;

@Getter
public enum BiddingEvaluationStateEnum {
    BD_NOT_RECEIVED("BD_NOT_RECEIVED"),              // Chưa nộp hồ sơ
    BD_RECEIVED("BD_RECEIVED"),                      // Đã nộp hồ sơ
    BD_EVA_WAITING("BD_EVA_WAITING"),               // Chờ đánh giá hồ sơ
    BD_EVA_DONE("BD_EVA_DONE"),                     // Đã đánh giá hồ sơ
    BD_EVA_RESULT_WAITING("BD_EVA_RESULT_WAITING"), // Chờ phê duyệt kết quả đánh giá
    BD_EVA_RESULT_APPROVED("BD_EVA_RESULT_APPROVED"); // Đã phê duyệt kết quả đánh giá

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