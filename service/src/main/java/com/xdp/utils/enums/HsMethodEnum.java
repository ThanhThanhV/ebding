package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum HsMethodEnum {
//    phương pháp xử lý tình huống
    NORMAL("NORMAL"), // thông thường, ko phải tình huống
    INVITE_NEGOTIATE("INVITE_NEGOTIATE"), // mời đàm phán
    RE_OFFER("RE_OFFER"), // chào lại giá
    ADJUST_BUDGET("ADJUST_BUDGET"), // điều chỉnh dự toán
    OTHER("OTHER"),// lựa chọn khác --> chưa làm
    CANCEL("CANCEL"),//hủy thầu
    CANCEL_RE_BIDDING("CANCEL_RE_BIDDING"); //hủy thầu và đấu thầu lại

    private final String value;

    HsMethodEnum(String value){
        this.value = value;
    }
}
