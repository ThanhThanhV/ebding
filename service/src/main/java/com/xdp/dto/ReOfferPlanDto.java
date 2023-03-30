package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class ReOfferPlanDto {
    //    cac buoc tien hanh
    private String processingOrder;
    //    thoi gian du kien
    private String intendTime;
    //    ngay thu
    private String day;
}
