package com.xdp.dto;

import com.google.gson.Gson;
import com.xdp.command.AcCreateUpdateCommand;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.Arrays;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class DocumentAppraisalReportDto {
    private String id;
    private Long companyId;

    private String type;

    private String biddingPackageCode;

    private String biddingPackageName;

    private String vendorSelectionMethod;

    private String baseInfoLegalInfo;

    private String generalDecisionLegalInfo;

    private String decisionAddGrounds;

    private String baseInfoAddGrounds;

    private String techProEvaluationReport;

    private String financeProposalReport;

    private String vendorSelectionSummary;

    private String propose;

    private String appraisalTeamComment;

    private String biddingType;

    private String contractType;

    private List<AppraisalContentDto> appraisalContents;

    public List<DecideDto> getGeneralDecisionLegalInfo() {
        try {
            if (this.generalDecisionLegalInfo == null) {
                return null;
            }
            return Arrays.asList(new Gson().fromJson(this.generalDecisionLegalInfo, DecideDto[].class));
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }

    public List<DecideDto> getBaseInfoLegalInfo() {
        try {
            if (this.generalDecisionLegalInfo == null) {
                return null;
            }
            return Arrays.asList(new Gson().fromJson(this.baseInfoLegalInfo, DecideDto[].class));
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }
}
