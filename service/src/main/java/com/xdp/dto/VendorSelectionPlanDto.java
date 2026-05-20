package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.protocol.types.Field;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class VendorSelectionPlanDto {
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
    private Integer status;
    private String currencyCode;
    private String requiredProfile;
    private String deliveryTerm;
    private String warrantyPeriod;
    private String createBy;
    private Instant createDate;
    private String updateBy;
    private Instant modifiedDate;
    private Long version;
    private String otherContent;
    private Long appraisalId;
    private String evaluateTime;

    //trang thai cuar vsp
    private Long processInstanceId;
    private String vspState;

    //trang thai cua tham dinh AprraisalVendorSelectionPlan
    private String avspState;
    private Integer supplierAllocation;// Phân bố sản lương cho các nhà thầu cung cấp

    //trạng thái gói thầu
    private String bidPackageState;
}
