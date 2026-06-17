package com.xdp.dto;

import com.google.gson.Gson;
import com.xdp.model.BiddingPackageApprovalItem;
import com.xdp.model.BpApprovalPropose;
import com.xdp.model.BpApprovalVendor;
import com.xdp.utils.constant.Constants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.Arrays;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class BpApprovalDto {
    private String uuid;
    private Long id;
    private String biddingPackageCode;

    private String biddingPackageName;

    //    giá trị gói thầu
    private BigDecimal totalAmount;

    private String vendorSelectionMethod;

    //    hinh thuc lua chon nha thau
    private String biddingType;

    private Integer partNumber;

    //    nguồn vốn
    private String fundResource;

    //    gia du toan tung phan
    private String partialEstimateAmount;

    //    tieu de
    private String title;

    //    can cu phap ly
    private String legalBase;

    //    can cu bo sung
    private String additionalGrounds;

    private String state;

    private String evaluationTime;

    private String type;

    private List<BpApprovalVendorReportDto> vendorReports;

    private List<BpApprovalPropose> proposes;

    private String authorLevel;

    private String createBy;

    private Instant createDate;

    private String updateBy;

    private Instant modifiedDate;

    private Long version;

    private String bpaState;
    private Long processInstanceId;

    private String prCode;
    private String contractCode;
    private String itemHHDV;
    private String itemExplanation;
    private String itemHdType;
    private String contractNumber;
    private String executionTime;
    private String reason;
    private String vendorId;
    private Instant startDate;
    private Instant endDate;
    private String currencyId;
    private BigDecimal totalValueBeforeTax;
    private BigDecimal taxAmount;
    private BigDecimal totalValueAfterTax;
    private String paymentTerms;

    List<BiddingPackageApprovalItem> items;
    private ProcurementRequestDto procurementRequest;
    private BiddingEvaluationDto biddingEvaluation;

    private List<BiddingPackageItemDto> biddingPackageItems;

    @Schema(description = "Workflow Config")
    @Builder.Default
    Map<String, Object> workflowConfig = new HashMap<>();

    public void buildConfigWorkflow() {
        if (workflowConfig == null) {
            workflowConfig = new HashMap<>();
        }
        workflowConfig.put("refApp", Constants.APPLICATION);
        workflowConfig.put("refEntity", Constants.Entity.bidding_package_approval.getValue());
        workflowConfig.put("refType", Constants.Entity.bidding_package_approval.getValue());
        workflowConfig.put("refId", getId());
    }

    public List<DecideDto> getLegalBase() {
        try {
            if (this.legalBase == null) {
                return null;
            }
            return Arrays.asList(new Gson().fromJson(this.legalBase, DecideDto[].class));
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }

    public List<BigDecimal> getPartialEstimateAmount() {
        try {
            if (this.partialEstimateAmount == null) {
                return null;
            }
            String[] partEstimateAmounts = this.partialEstimateAmount.split(";");
            List<BigDecimal> result = Arrays.stream(partEstimateAmounts).map(BigDecimal::new).collect(Collectors.toList());
            return result;
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }
}
