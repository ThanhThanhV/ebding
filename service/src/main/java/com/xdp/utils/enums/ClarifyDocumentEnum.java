package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum ClarifyDocumentEnum {

    NEW("NEW"), //trạng thái mới chưa gửi câu hỏi
    RECIEVE("RECIEVE"), //--> trạng thái đã nhận câu hỏi sau khi gửi
    RECIEVE_PORTAL("RECIEVE_PORTAL"), //--> trạng thái đã nhận câu hỏi sau khi gửi
    PENDING("PENDING"), //--> trạng thái đang xử lý câu hỏi
    PENDING_PORTAL("PENDING_PORTAL"), //--> trạng thái đang xử lý câu hỏi
    SIGNING("SIGNING"), //--> đang trình kí
    APPROVED("APPROVED"),
    RETRIEVE("RETRIEVE"),
    CANCELED_EOFFICE("CANCELED_EOFFICE"),
    COMPLETE("COMPLETE"),
    REJECT("REJECT");
    private final String value;
    ClarifyDocumentEnum(String value){
        this.value = value;
    }
}
