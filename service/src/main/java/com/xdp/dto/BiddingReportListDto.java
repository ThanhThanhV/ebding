package com.xdp.dto;

import com.google.gson.Gson;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class BiddingReportListDto {
    private String uuid;
    private Long id;
    private String code;
    private String type;
    private String state;
    private String brState;
    private String biddingPackageCode;
    private String biddingPackageName;
    private Date emitDate;
    private String propose;
    private String reason;
    private String biddingType;
    private String typeReport;
    private String contractType;
    private String vendorSelectionMethod;
    private Long processInstanceId;

    private Date createdDate;
    private String createdBy;
}
