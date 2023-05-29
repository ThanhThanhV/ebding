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
public class DecideCreateDto {
    private String ebiddingType;
    private String number;
    private Date releaseDate;
    private String releaseOffice;
    private String description;
    private Date effectDate;

    private String refType;
    private String refId;
    private String biddingPackageCode;
    private String filterOption;

    private String refOption;
    private String letterType;
}
