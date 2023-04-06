package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class TotalPriceDto {
    private String partCode;
    private Date negotiationDate;
    private String biddingPrice;
    private String tax;
    private String totalPrice;
}
