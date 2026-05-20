package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class DecideCreateDto {
    private String ebiddingType;
    private String number;
    private Instant releaseDate;
    private String releaseOffice;
    private String description;
    private Instant effectDate;

    private String refType;
    private String refId;
    private String biddingPackageCode;
    private String filterOption;

    private String refOption;
    private String letterType;
}
