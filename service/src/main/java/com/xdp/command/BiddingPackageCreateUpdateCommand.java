package com.xdp.command;

import com.xdp.utils.ValidList;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class BiddingPackageCreateUpdateCommand implements Serializable {
    private String code;
    @NotBlank(message = "name_not_null")
    private String name;
    //    hinh thuc lua chon nha thau
    @NotBlank(message = "bidding_type_not_null")
    private String biddingType;
    //    phuong thuc lua chon nha thau
    private String vendorSelectionMethod;
    @NotBlank(message = "bidding_package_type_not_null")
    private String biddingPackageType;
    private BigDecimal totalAmount;
    private String totalAmountInWord;
    private BigDecimal estimatedCost;
    private String estimatedCostInWord;
    private String prNumbers;
    private BigDecimal taxAmount;
    private String currencyCode;
    private Integer executionTerm;
    private String executionTimeUnit;
    private Integer warrantyTerm;
    private String warrantyTimeUnit;
    private Integer deliverTerm;
    private String deliverTimeUnit;
    private String fundResource;
    private String contractType;
    private String divisionRefNos;
    private String biddingForm;
    private String refOtherBiddingPackageCode;
    private BigDecimal logisticCost = BigDecimal.valueOf(0);
    private BigDecimal contingencyCost = BigDecimal.valueOf(0);
    private Integer procurementPlan; // Phương án mua sắm
    private Integer tenderDesignationClause;// Điều khoản chỉ định thầu tham chiếu
    private List<BiddingPackageItemCreateCommand> items;
    @Valid
    private List<BiddingPackageVendorCommand> vendors;
//    @Valid
//    @NotEmpty
//    private ValidList<EmployeesCommand> buyers;
    private List<BiddingCostCommand> costs;
    private String buyer;
    private String buyerFullName;
    private String buyerUnit;
    private String email;
    private List<PrInBiddingPackageCommand> prCosts;
    private String type;
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @Log4j2
    public static class BiddingPackageItemCreateCommand implements Serializable{
        @NotBlank
        private String prItemId;
        @NotBlank
        private String materialCode;
        @NotBlank
        private String materialName;
        @NotBlank
        private String prNumber;
        private String specifications;
        private String partNo;
        private String manufacturer;
        private String equivalentManufacturer;
        private BigDecimal quantity;
        private String unit;
        private BigDecimal valuationPrice;
        private String currencyCode;
        private BigDecimal netPrice;
        private BigDecimal taxAmount;
        private BigDecimal totalAmount;
        private String purpose;
        private String remark;
        @NotBlank
        private String itemNumber;
        private String divisionRefNo;
        private BigDecimal pricePerUnit;
    }
}
