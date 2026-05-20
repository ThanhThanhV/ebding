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
public class DaReportShortlistDto {
    private String uuid;

    private Long id;

    private Long companyId;

    private String type;

    private String state;

    private String biddingPackageCode;

    private String biddingPackageName;

    private String vendorSelectionMethod;

    private String bidSolicitorPropose;

    private String expertTeamPropose;

    private String appraisalTeamPropose;

    private String biddingType;

    private String contractType;

    private String decisionAddGrounds;

    private String baseInfoAddGrounds;

    private String techProEvaluationReport;

    private String financeProposalReport;

    private String vendorSelectionSummary;

    //    ý kiến của tổ thẩm định
    private String appraisalTeamComment;

    //    ve y kien khac biet bao luu
    private String expertDiffOpinionComment;

    private String expertDiffAppraisalComment;

    private String bidDiffOpinionComment;

    private String bidDiffAppraisalComment;
    private Long processInstanceId;
    private String darState;

    private Instant createdDate;
    private String createdBy;
}
