package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.math.BigDecimal;
import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class BidsBaseInfoDto {
    private String uuid;
    private Long id;
    private String bidsOpenReportId;
    private String vendorCode;
    private String formalName;
    private String shortName;
    private String bidsOriginCopyNumber;
    private String effectiveBids;
    private String bidGuarantee;
    private String durationOfContract;
    private BigDecimal bidAmount; // giá dự thầu trước giảm giá
    private BigDecimal discountAmount; // tổng giảm giá
    private BigDecimal actualAmount; // giá sau giảm giá
    private String remark;
    private String requestWithdrawalBids;
    private String sealingStatusBids;
    private String originalInfo;
    private String copyNumber;
    private String validityPeriodProposal;
    private String tenderGuaranteeInfo;
    private String contractExecutionTime;
    private String sealStatusFp;
    private String qualifiedTechnicalScore;
    private String bidFormUnderFp;
    private String extensionLetter;
    private String partCode;
    private Integer status;
    private String createBy;
    private Date createDate;
    private String updateBy;
    private String note;
    private Date modifiedDate;
    private Long version;
    private String borState;
    private Long processInstanceId;
}
