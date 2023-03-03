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
public class BidsVendorDto {
    private String id;
    private String bidsOpenReportId;
    private String vendorCode;
    private String vendorShortName;
    private String formalName;
    private String taxIdentificationNumber;
    private String representative;
    private String position;
    private String result;
}
