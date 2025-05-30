package com.xdp.dto;

import com.google.gson.Gson;
import com.xdp.command.BiddingPackageCancelCommand;
import com.xdp.command.PrInBiddingPackageCommand;
import com.xdp.model.BiddingPackagePart;
import com.xdp.utils.StringFormat;
import com.xdp.utils.ValidList;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class BiddingPackageDto {
    private String id;
    private String code;
    private String name;
    //    hinh thuc lua chon nha thau
    private String biddingType;
    //    phuong thuc lua chon nha thau
    private String vendorSelectionMethod;
    private String biddingPackageType;
    private BigDecimal totalAmount;
    private String totalAmountInWord;
    private BigDecimal estimatedCost;
    private String estimatedCostInWord;
    //    goi thau duoc chia thanh nhieu goi
    private Integer packageNumber;
    private BigDecimal taxAmount;
    private String state;
    //    danh sach don hang
    private String prNumbers;
    private String currencyCode;
    private Integer executionTerm;
    private String executionTimeUnit;
    private Integer warrantyTerm;
    private String warrantyTimeUnit;
    private Integer deliverTerm;
    private String deliverTimeUnit;
    private String fundResource;
    private String contractType;
    private Date closeTime;
    private Date openTime;
    private Date newCloseTime;
    private Date newOpenTime;
    private Integer validityBids;
    private String validityBidsTimeUnit;
    private Integer modifiedValidityBids;
    private String modifiedValidityBidsTimeUnit;
    private Long effectiveBiddingDocumentTime; // thời gian hiệu lực của HSDT/HSYC
    private String effectiveBiddingDocumentUnit; // đơn vị hiệu lực của HSDT
    private Long bidEffectiveCoverTime; // hiệu lực của đảm bảo, bảo lãnh
    private String bidEffectiveCoverUnit;
    private String divisionRefNos;
    private String buyerUnit;
    private String buyerUnitName;
    private String reply;
    private String biddingForm;
    private Long extensionNumber;
    private String evaluate;
    private Integer documentSentVendor;
    private String email;
    private String buyer;
    private String buyerFullName;
    private Date portalOnPublishDate;
    private Date biddingDocumentPublish;
    private Integer status;
    private String createBy;
    private Date createDate;
    private String updateBy;
    private Date modifiedDate;
    private Date filterCloseTime;
    private Long version;
    private List<String> partCodeList;
    private Object vendorSelectionPlan;

    private String partCodes;
    private String currentPartCodes;
    private String cancelReason;
    private String task;
    private List<BpCancelProps> bpCancelProps;
    private String overCostEstimate;
    private List<BiddingPackagePart> bpParts;
    private String deliveryTerm;
    private String warrantyPeriod;
    private String durationOfContract;
    private List<String> partCodeCVDP;
    private String refOtherBiddingPackageCode;
    private int view;
    private List<PrInBiddingPackageDto> prCosts;
    private String type;

    private String bpaState;
    private Long processInstanceId;

    // Chào hàng cạnh trạnh, code: 1
    // Chỉnh định thầu  code: 2
    private Integer procurementPlan; // Phương án mua sắm

    // Điều khoản chỉ định thầu tham chiếu
    //Trong AOP hoặc chỉ đạo của BOD, code: 1
    //Yêu cầu khẩn cấp code: 2
    //Tenderlist có HĐNT, code: 3
    // Đơn hàng <=100 triệu, code: 4
    //Gói thầu tư vấn <=200 triệu, code: 5
    //Gói thầu dự án <= 2 tỷ"), code: 6
    //Gói thầu hoạt động <=300 triệu, code: 7
    private Integer tenderDesignationClause;


    private String biddingMethod; // Phương thức LCNT
    private List<String> deploymentTeamIds; // tổ triển khai (thông tin tổ triển khai)
    private String description; // miêu tả  (thông tin tổ triển khai)
    private String executionTime; // ngày thực hiện (thông tin tổ triển khai)
    private List<DeploymentTeamDto> deploymentTeam;

    public List<String> getPartCodes() {
        try {
            if (this.partCodes == null) {
                return null;
            }
            return StringFormat.parsToList(this.partCodes, ";");
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }

    public List<String> getCurrentPartCodes() {
        try {
            if (this.currentPartCodes == null) {
                return null;
            }
            return StringFormat.parsToList(this.currentPartCodes, ";");
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }

    public List<BiddingPackageCancelCommand> getCancelReason(){
            try {
                if (this.cancelReason == null) {
                    return null;
                }
                return Arrays.asList(new Gson().fromJson(this.cancelReason, BiddingPackageCancelCommand[].class));
            } catch (Exception ex) {
                log.error(ex.getMessage());
                return null;
            }
        }
}
