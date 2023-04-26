package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import javax.persistence.Column;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class BpApprovalCreateUpdateCommand implements Serializable {
    @NotNull
    private String biddingPackageCode;
    @NotNull
    private String biddingPackageName;
    private BigDecimal totalAmount;
    private String vendorSelectionMethod;
    private String biddingType;
    private Integer partNumber;
    private String fundResource;
    private List<BigDecimal> partialEstimateAmount;
    private String title;
    private List<DecisionCommand> legalBase;
    private String additionalGrounds;
    private String evaluationTime;
    private String type;
    private List<BpApprovalProposeCommand> proposes;
    private List<BpApprovalVendorCommand> vendors;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @Log4j2
    public static class BpApprovalVendorCommand implements Serializable {
        private String vendorCode;
        private String vendorName;
        private String rank;
        private String partCode;
        private Boolean negotiatingStatus;
        private Boolean approveStatus;
        private String workContent;
        private String executionTime;
        private String evaluationResult;
        private String remark;
        private String summary;
        private String techEvaluationStatus;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @Log4j2
    public static class BpApprovalProposeCommand implements Serializable {
        private String partCode;
        private Boolean changeEstimate;
        private String financeResource;
        private String remark;
        private String warrantyTime;
        private String estimateRemark;
    }
}
