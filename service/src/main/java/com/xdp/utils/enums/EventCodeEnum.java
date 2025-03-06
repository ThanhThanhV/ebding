package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum EventCodeEnum {
    POLICY_DEPLOYMENT("ebidding.policy_and_deploy"), // chủ trương và tổ triển khai
    TENDER_NOTICE("ebidding.tender-notice"),  // thông báo mời thầu
    PORTAL_MOTION("ebidding.portal_motion"), // vendor tương tác với hệ thống
    VENDOR_ACTION("ebidding.vendor_action"), // thao tác với vendor: tạo, gán, .., tùy theo action
    PACKAGE_ACTION("ebidding.package_action"), // cho hủy thầu, mời thầu, chào lại giá ..
    MOVE_FILE("ebidding.move_file_to_server"), // move file
    BIDDING_CHANGE_STATE("ebidding.change_state"),// thay đổi trạng thái gói thầu
    SUBMIT_QUOTE("ebidding.submit_quote"), // xác nhận nộp hsdt
    SEND_REGISTER("ebidding.send_register"), //gửi mail khi đăng kí
    SEND_CLARIFYING_ANSWER("ebidding.send_clarifying_answer"),  // gửi câu trả lời làm rõ
    CLARIFYING_QUESTION_ACTION("ebidding.clarifying_question_action"), // câu hỏi làm rõ
    CONFIRM_SUBMISSION_REFERRAL("ebidding.confirm_submission_referral"), // xác nhận nộp uỷ nhiệm chi, giấy giới thiệu
    CHANGE_BUYER("ebidding.change_buyer"),// đổi buyer
    SYNC_SUCCESS_BIDDING("ebidding.sync_success_bidding"),// PO được release
    SYNC_FAIL_BIDDING("ebidding.sync_fail_bidding"),// PO đồng bộ không thành công
    SYNC_ERROR_BIDDING("ebidding.sync_error_bidding"),// Lỗi đồng bộ PO

    //so tuyen ncc
    PASS_PRE_VALUATE("ebidding.letter_approve"), //phe duyet ncc
    CLARIFY_PRE_VALUATE("ebidding.letter_clarification"), //yeu cau lam ro
    FAIL_PRE_VALUATE("ebidding.letter-fail"), //tu choi ncc
    INVITE("ebidding.letter-invite") //moi nha cc dang ky
    ;

    private final String value;
    EventCodeEnum(String value){
        this.value = value;
    }
}
