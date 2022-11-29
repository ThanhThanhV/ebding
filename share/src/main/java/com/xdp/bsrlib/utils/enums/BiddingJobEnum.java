package com.xdp.bsrlib.utils.enums;

import lombok.Getter;

import java.util.HashMap;
import java.util.stream.Stream;

@Getter
public enum BiddingJobEnum {
    JOB_CREATE_POLICY("bid_job_create_policy"),
    JOB_CHECK_TECHNIC_BRIEFCASE("bid_job_check_technic_briefcase"),
    JOB_DOCUMENTARY("bid_job_documentary");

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
