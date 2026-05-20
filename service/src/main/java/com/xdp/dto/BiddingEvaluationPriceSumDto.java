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
public class BiddingEvaluationPriceSumDto {
    private Long companyId;
    private Long vendorId;
    private Long itemId;
    private Double price;
    private Double standardPrice;
}

