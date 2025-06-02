package com.xdp.command;

import com.xdp.dto.DeploymentTeamDto;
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
    @NotBlank(message = "bidding_package_type_not_null")
    private String biddingPackageType; // loại đơn hàng

    @NotBlank(message = "bidding_type_not_null")
    private String biddingType; // Hình thức LCNT
    @NotBlank(message = "bidding_method_not_null")
    private String biddingMethod; // Phương thức LCNT
    private String vendorSelectionMethod;

    private String currencyCode; // đơn vị tiền tệ
    private String prNumbers;
    @NotEmpty
    private List<String> deploymentTeamIds; // tổ triển khai (thông tin tổ triển khai)
    private String description; // miêu tả  (thông tin tổ triển khai)
    @NotEmpty
    private List<DeploymentTeamDto> deploymentTeam; // bộ phận mua sắm  (thông tin tổ triển khai)
    private String executionTime; // ngày thực hiện (thông tin tổ triển khai)

    //    private BigDecimal totalAmount;
//    private String totalAmountInWord;
    private BigDecimal estimatedCost;
//    private String estimatedCostInWord;
//    private String prNumbers;
//    private BigDecimal taxAmount;
//    private Integer executionTerm;
//    private String executionTimeUnit;
//    private Integer warrantyTerm;
//    private String warrantyTimeUnit;
//    private Integer deliverTerm;
//    private String deliverTimeUnit;
    private String fundResource;
//    private String contractType;
//    private String divisionRefNos;
//    private String biddingForm;
//    private String refOtherBiddingPackageCode;
//    private BigDecimal logisticCost = BigDecimal.valueOf(0);
//    private BigDecimal contingencyCost = BigDecimal.valueOf(0);
//    private Integer procurementPlan; // Phương án mua sắm
//    private Integer tenderDesignationClause;// Điều khoản chỉ định thầu tham chiếu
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
