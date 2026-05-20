package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Set;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class SingleContractCheckBiddingDto {
    private String biddingCode;
    private String orderType;
    private String contractType;
    private String vendorCode;
    private Set<String> partAll;
    private Set<String> partRemain;
}
