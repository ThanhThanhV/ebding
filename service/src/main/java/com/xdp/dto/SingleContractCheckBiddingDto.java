package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class SingleContractCheckBiddingDto {
    private String biddingCode;
    private String orderType;
    private String contractType;
    private Integer partAll;
    private String partRemain;
}
