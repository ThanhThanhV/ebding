package com.xdp.utils.constant;

import com.xdp.lib.utils.BusinessState;
import lombok.Getter;

public enum BusinessCode implements BusinessState {
    // mã - loại lỗi - message thông báo
    signing_failed("6001", "business_exception", "signing_failed"),
    session_eoffice_not_match("6001", "business_exception", "session_eoffice_not_match"),
    cannot_create_tender_notice("6001", "business_exception", "cannot_create_tender_notice"),
    file_is_empty("6002", "business_exception", "file_is_empty");
    @Getter
    String code;
    @Getter
    String title;
    @Getter
    String msg;

    private BusinessCode(String code, String title, String msg) {
        this.code = code;
        this.msg = msg;
        this.title = title;
    }
}
