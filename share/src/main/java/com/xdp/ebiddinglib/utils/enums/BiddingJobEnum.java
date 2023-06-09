package com.xdp.ebiddinglib.utils.enums;

import lombok.Getter;

import java.util.HashMap;
import java.util.stream.Stream;

@Getter
public enum BiddingJobEnum {
//    JOB_CREATE_POLICY("bid_job_create_policy"), // lập chủ trương
//    JOB_CHECK_TECHNIC_BRIEFCASE("bid_job_check_technic_briefcase"), // đánh giá hồ sơ kỹ thuật
//    JOB_DOCUMENTARY("bid_job_documentary"), // công văn
    JOB_REQUEST_OPEN_BIDDING("bid_job_request_open_bidding"), // xin mở thầu
    JOB_REQUEST_EXTEND_BIDDING("bid_job_request_extend_bidding"), // xin gia hạn
    JOB_REQUEST_CANCEL_BIDDING("bid_job_request_cancel_bidding"), // xin hủy thầu
    JOB_REQUEST_CANCEL_OR_REBIDDING("bid_job_request_cancel_or_rebidding"), // xin hủy thầu hoặc đấu thầu lại
    JOB_HANDLE_SITUATION_AFTER_EVALUATION("bid_job_handle_situation_after_evaluation"),
//    JOB_REQUEST_RESULT("bib_job_result"),
    TECHNICAL_RESULT("technical_result"),
    CONTRACTOR_SELECTION_RESULT("contractor_selection_result"),
    JOB_REQUEST_PLAN("bid_job_plan"),
    JOB_REQUEST_OTHER("bid_job_other");

    private final String value;

    BiddingJobEnum(String value){
        this.value = value;
    }

    public static Stream<BiddingJobEnum> stream() {
        return Stream.of(BiddingJobEnum.values());
    }

    public static HashMap<String, String> getList() {
        HashMap<String, String> res = new HashMap<>();
        for(BiddingJobEnum s : values()){
            res.put(s.name(), s.getValue());
        }
        return res;
    }
}
