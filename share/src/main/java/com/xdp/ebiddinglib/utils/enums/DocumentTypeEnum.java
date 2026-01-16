package com.xdp.ebiddinglib.utils.enums;

import lombok.Getter;

import java.util.HashMap;
import java.util.stream.Stream;

@Getter
public enum DocumentTypeEnum {
    DOC_TYPE_STATEMENT("doc_type_statement"), // To  comtrình
    DOC_TYPE_DECIDE("doc_type_decide"), // quyết định
    DOC_TYPE_REPORT("doc_type_report"), // báo cáo
    DOC_TYPE_NOTE("doc_type_note"), // biên bản
    DOC_TYPE_NOTIFICATION("doc_type_notification"), // thông báo
    DOC_TYPE_DOCUMENTARY("doc_type_documentary"), // Công văn
    DOC_TYPE_BRIEF_TENDER_OFFER("doc_type_brief_tender_offer"), // Hồ sơ moi thầu
    DOC_TYPE_REQUEST_DOCUMENTARY("doc_type_request_documentary"), // Hồ sơ yêu cầu
    DOC_TYPE_ATTEND_BIDDING_DOCUMENTARY("doc_type_attend_bidding_documentary"), // Hồ sơ dự thầu
    DOC_TYPE_TECHNICAL_ATTEND_BIDDING_DOCUMENTARY("doc_type_technical_attend_bidding_documentary"), // Hồ sơ đe xuất kỹ thuật
    DOC_TYPE_FINANCIAL_ATTEND_BIDDING_DOCUMENTARY("doc_type_financial_attend_bidding_documentary"), // Hồ sơ đe xuất tài chính
    DOC_TYPE_ADDITIONAL_ATTEND_BIDDING_DOCUMENTARY("doc_type_additional_attend_bidding_documentary"), // Hồ sơ đe xuất
    DOC_TYPE_PAYMENT_ORDER_NOTE("doc_type_payment_order_note"), // Ủy nhiệm chi
    DOC_TYPE_LETTER_OF_INTRODUCTION("doc_type_letter_of_introduction"), // Giấy giới thiệu
    DOC_TYPE_REOFFER_DOCUMENTARY("doc_type_reoffer_documentary"), // Báo giá lại
    DOC_TYPE_APPRAISAL_REPORT("doc_type_appraisal_report"), // báo cáo thẩm định
    DOC_TYPE_EVALUATION_COUPON("doc_type_evaluation_coupon"), // Phiếu đánh giá
    DOC_TYPE_OFFER_PRICE_LIST("doc_type_offer_price_list"), // Biểu giá chào
    //    DOC_TYPE_USER_GUIDE("doc_type_user_guide"), // hướng dẫn sử dụng
    DOC_TYPE_CONTRACT("doc_type_contract"),  // hợp đồng
    DOC_TYPE_CLEAR_REQUEST_DOCUMENTARY("doc_type_clear_request_documentary"), // Làm rõ Hồ sơ yêu cầu
    DOC_TYPE_CLEAR_ATTEND_BIDDING_DOCUMENTARY("doc_type_clear_attend_bidding_documentary"), // Làm rõ Hồ sơ dự thầu
    DOC_TYPE_REQUIREMENT_LETTER("doc_type_requirement_letter"), // Phiếu yêu cầu

    ;

    private final String value;

    DocumentTypeEnum(String value){
        this.value = value;
    }

    public static Stream<DocumentTypeEnum> stream() {
        return Stream.of(DocumentTypeEnum.values());
    }

    public static HashMap<String, String> getList() {
        HashMap<String, String> res = new HashMap<>();
        for(DocumentTypeEnum s : values()){
            res.put(s.name(), s.getValue());
        }
        return res;
    }
}
