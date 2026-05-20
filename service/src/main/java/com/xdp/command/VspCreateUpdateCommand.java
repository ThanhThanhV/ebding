package com.xdp.command;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class VspCreateUpdateCommand implements Serializable {
    private Long id;
    @NotBlank
    private String biddingPackageCode;
    private String biddingPackageName;
    private String contractType;
    private BigDecimal totalAmount;
    private BigDecimal estimateCost;
    private String vendorSelectionMethod;
//    @NotBlank
    private String authorizationLevel;
    private String biddingType;
    private Instant startDate;
    private Instant endDate;
    private String fundResource;
    private String prNumbers;
    private String divisionRefNos;
//    @NotNull
    private String durationOfContract;
//    @NotNull
    private Instant estimateStartTime;
    private Integer publishTimeNo;
    private String publishTimeUnit;
    @NotNull
    private Integer partNumber;
    private String currencyCode;
    private String requiredProfile;
    private String deliveryTerm;
    private String warrantyPeriod;
    private String otherContent;
//    @NotNull
    private Instant expectedReleaseTime;
//    @NotNull
    private Instant expectedExpireTime;
//    @NotNull
    private Instant expectedApproveTime;
//    @NotNull
    private Instant expectedContractTime;
    private String state; //thêm tạm đe chuyển trạng thái
    private String evaluateTime;
    private Integer supplierAllocation;// Phân bố sản lương cho các nhà thầu cung cấp
    @Valid
    private List<VspPartCreateCommand> parts;
    @Valid
    private List<VspDecisionCreateCommand> decisions;

    private List<BiddingPackageVendorCommand> shortList;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @Slf4j
    public static class VspDecisionCreateCommand implements Serializable{
        @NotBlank
        private String number;
        private String effectDate;
        private String releaseDate;
        private String description;
        private String releaseOffice;
        private String decision;
        private String type;
    }
}
