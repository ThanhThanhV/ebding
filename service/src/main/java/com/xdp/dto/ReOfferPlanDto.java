package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class ReOfferPlanDto {
    //    cac buoc tien hanh
    private String processingOrder;
    //    thoi gian du kien
    private String intendTime;
    //    ngay thu
    private String day;
}
