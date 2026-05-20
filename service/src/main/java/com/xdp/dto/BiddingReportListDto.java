package com.xdp.dto;

import com.google.gson.Gson;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class BiddingReportListDto {
    private String uuid;
    private Long id;
    private String code;
    private String type;
    private String state;
    private String brState;
    private String biddingPackageCode;
    private String biddingPackageName;
    private Instant emitDate;
    private String propose;
    private String reason;
    private String biddingType;
    private String typeReport;
    private String contractType;
    private String vendorSelectionMethod;
    private Long processInstanceId;

    private Instant createdDate;
    private String createdBy;
}
