package com.xdp.dto;

import com.xdp.utils.constant.Constants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class VendorSelectionPlanDetailDto {
    private String uuid;
    private Long id;
    private String biddingPackageCode;
    private String biddingPackageName;
    private String contractType;
    private BigDecimal totalAmount;
    private BigDecimal estimateCost;
    private String vendorSelectionMethod;
    private String authorizationLevel;
    private String state;
    private String biddingType;
    private String fundResource;
    private String prNumbers;
    private String divisionRefNos;
    private String durationOfContract;
    private Instant estimateStartTime;
    private Instant startDate;
    private Instant endDate;
    private Integer partNumber;
    private Integer publishTimeNo;
    private String publishTimeUnit;
    private String reply;
    private String currencyCode;
    private String requiredProfile;
    //    thoi han giao hang
    private String deliveryTerm;
    //    thoi han bao hanh
    private String warrantyPeriod;
    private Integer status;
    private String createBy;
    private Instant createDate;
    private String updateBy;
    private Instant modifiedDate;
    private Long version;
    private Instant signDay;
    private List<Object> decisions;
    private List<VspPartDto> vspParts;
    private String otherContent;
    private String evaluateTime;

    private Long processInstanceId;
    private String vspState;

    private Instant expectedReleaseTime; //thời gian dự kiến phát hành
    private Instant expectedExpireTime; //thời gian dự kiến hết hạn nộp hồ sơ
    private Instant expectedApproveTime; //thời gian dự kiến phê duyệt kết quả lựa chọn
    private Instant expectedContractTime;
    private Long appraisalId;
    private Integer supplierAllocation;// Phân bố sản lương cho các nhà thầu cung cấp


    @Schema(description = "Workflow Config")
    @Builder.Default
    Map<String, Object> workflowConfig = new HashMap<>();

    public void buildConfigWorkflow(Long id) {
        if (workflowConfig == null) {
            workflowConfig = new HashMap<>();
        }
        workflowConfig.put("refApp", Constants.APPLICATION);
        workflowConfig.put("refEntity", Constants.Entity.vendor_selection_plan.getValue());
        workflowConfig.put("refType", Constants.Entity.vendor_selection_plan.getValue());
        workflowConfig.put("refId", id);
    }
}
