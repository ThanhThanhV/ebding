package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class TotalPriceDto {
    private String partCode;
    private Instant negotiationDate;
    private String biddingPrice;
    private String tax;
    private String totalPrice;
}
