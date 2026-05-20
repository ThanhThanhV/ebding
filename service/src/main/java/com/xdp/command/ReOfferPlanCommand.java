package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class ReOfferPlanCommand implements Serializable {
//    cac buoc tien hanh
    private String processingOrder;
//    thoi gian du kien
    private String intendTime;
//    ngay thu
    private String day;
}
