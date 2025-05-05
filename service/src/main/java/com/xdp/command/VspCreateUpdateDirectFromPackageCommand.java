package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class VspCreateUpdateDirectFromPackageCommand implements Serializable {
    private String id;
    @NotBlank
    private String biddingPackageCode;
    private String biddingPackageName;
    private BigDecimal totalAmount;
    private BigDecimal estimateCost;
    private String vendorSelectionMethod;
    private String biddingType;
    private String fundResource;
    private String prNumbers;
    private String publishTimeUnit;
    private Integer partNumber;
    private String currencyCode;
    private String requiredProfile;
    private String deliveryTerm;
    private String warrantyPeriod;
    private String otherContent;

    private Date estimateStartTime;
    private String contractType;
    private String authorizationLevel;
    private String divisionRefNos;
    private String durationOfContract;
    private Integer publishTimeNo;

    @Valid
    private List<VspPartCreateCommand> parts;

}
