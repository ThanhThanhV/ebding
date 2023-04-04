package com.xdp.dto;

import com.google.gson.Gson;
import com.xdp.utils.enums.BiddingReportTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class BiddingReportDto {
    private String id;
    private String code;
    private String type;
    private String state;
    private String biddingPackageCode;
    private String biddingPackageName;
    private String vendorSelectionMethod;
    private Date emitDate;
    private String decisions; // quyết định
    private String negotiateContract; // quyết định
    private String letters; // công văn
    private String propose;
    private String reason;
    private String generalDecisionLegalInfo;
    private String baseInfoLegalInfo;
    private String decisionAddGrounds;
    private String baseInfoAddGrounds;
    private String techProEvaluationReport;
    private String financeProposalReport;
    private String vendorSelectionSummary;
    private String appraisalTeamComment;
    private String biddingType;
    private String contractType;

    public List<DecideDto> getDecisions() {
        try {
            if (this.decisions == null) {
                return null;
            }
            return Arrays.asList(new Gson().fromJson(this.decisions, DecideDto[].class));
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }

    public List<DecideDto> getLetters() {
        try {
            if (this.letters == null) {
                return null;
            }
            return Arrays.asList(new Gson().fromJson(this.letters, DecideDto[].class));
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }

    public Object getPropose() {
        try {
            if (this.propose == null) {
                return null;
            }
            if (Objects.equals(this.type, BiddingReportTypeEnum.EVALUATE_FINANCIAL_REPORT.getValue())){
                return Arrays.asList(new Gson().fromJson(this.propose, BiddingReportProposeDto[].class));
            } else {
                return this.propose;
            }
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }

    public Object getNegotiateContract() {
        try {
            if (this.negotiateContract == null) {
                return null;
            }
            return Arrays.asList(new Gson().fromJson(this.negotiateContract, BiddingReportNegotiateContractDto[].class));
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }
}
