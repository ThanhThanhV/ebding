package com.xdp.utils.constant;

import com.xdp.lib.utils.BusinessState;

public enum ValidationCode implements BusinessState {
    // mã - loại lỗi - message thông báo
    document_not_found("1000","validate_input","document_not_found"),
    signing_failed("1000","validate_input","signing_failed"),
    not_yet_choice_document_to_sign("1000","validate_input","not_yet_choice_document_to_sign");
    String code;
    String title;
    String msg;

    private ValidationCode(String code, String title, String msg) {
        this.code = code;
        this.msg = msg;
        this.title = title;
    }
    public String getCode() {
        return this.code;
    }
    @Override
    public String getTitle() {
        return title;
    }
    @Override
    public String getMsg() {
        return msg;
    }
}
