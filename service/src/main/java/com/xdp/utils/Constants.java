package com.xdp.utils;

import com.xdp.lib.utils.BusinessState;
import com.xdp.lib.utils.MessageContext;
import lombok.Getter;

public class Constants extends com.xdp.lib.utils.Constants {

    public enum ValidationCode implements BusinessState {
        code_is_empty("7001", "request_not_accept", "code_is_empty"),
        name_is_empty("7002", "request_not_accept", "name_is_empty"),
        type_is_empty("7003", "request_not_accept", "type_is_empty"),
        parent_code_invalid("7004", "request_not_accept", "parent_code_invalid"),
        ;
        @Getter
        String code;
        @Getter
        String title;
        @Getter
        String msg;

        ValidationCode(String code, String title, String msg) {
            this.code = code;
            this.msg = msg;
            this.title = title;
        }

    }

    public enum BusinessCode implements BusinessState {
        entity_not_found("6001", "business_exception", "entity_not_found"),
        duplicate_data_with_code("6002", "business_exception", "duplicate_data_with_code"),
        save_context_data_error("6003", "business_exception", "save_context_data_error"),
        not_allow_create("6004", "business_exception", "not_allow_create");

        String code;
        String title;
        String msg;

        BusinessCode(String code, String title, String msg) {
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

    public static String getLocalisedText(String code) {
        return MessageContext.getMessage(code);
    }

}