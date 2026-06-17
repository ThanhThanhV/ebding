package com.xdp.dto;

import com.google.gson.Gson;
import com.xdp.model.SingleContractDecision;
import com.xdp.model.SingleContractItem;
import com.xdp.utils.constant.Constants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import jakarta.persistence.Column;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.Arrays;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class SingleContractDto {
    private String uuid;
    private Long id;
    private String contractNumber;
    private String contractName;
    private String biddingCode;
    private String biddingName;
    private BigDecimal biddingPrice;
    private String biddingCurrency;
    private String orderType; // loại đơn hàng
    private String contractType; // loại hợp đồng
    private Integer warrantyPeriod; // thời hạn bảo hành
    private String warrantyPeriodUnit; // đơn vị thời hạn bảo hành
    private Instant effectiveDate;         // Ngày hiệu lực
    private Instant expirationDate;        // Ngày hết hiệu lực
    private String note;

    private String biddingType;
    private String vendorSelectionMethod;
    private String requestUnit;

    private String partCode;
    //bên A
    private String companyNameA;
    private String addressA;
    private String userNameA;
    private String pronounceA; // danh xưng
    private String representA; // đại diện
    private String roleA;
    private String authorNumberA; // Theo ủy quyền số
    private Instant authorDateA; // ngày ủy quyền
    private String phoneNumberA;
    private String faxA;
    private String bankNumberA;
    private String bankA;
    private String bankBranchA;
    private String taxCodeA;
    //bên B
    private String companyNameB;
    private String companyCodeB;
    private String bankOwner;
    private String addressB;
    private String representB; // đại diện
    private String phoneNumberB;
    private String roleB;
    private String faxB;
    private String bankNumberB;
    private String bankB;
    private String bankBranchB;
    private String bankAddressB;
    private String taxCodeB;
    // liên danh
    private Boolean jointName; // có liên danh hay k
    private String companyNameJoint;
    private String addressJoint;
    private String representJoint; // đại diện
    private String phoneNumberJoint;
    private String roleJoint;
    private String faxJoint;
    private String bankNumberJoint;
    private String bankJoint;
    private String bankBranchJoint;
    private String bankAddressJoint;
    private String taxCodeJoint;

    //Thông tin thanh toán
    private String guaranteeValidity; // hiệu lực bảo lãnh
    private String bidCoverValue; // giá trị đảm bảo dự thầu
    private BigDecimal provisionalValue; //Giá trị tạm tính
    private Integer processTime; // thời gian đảm bảo thực hiện hợp đồng
    private String processTimeUnit; //
    private String currencyPay; // đồng tiền thanh toán
    private String paymentMethod;
    private String deliveryTime; // thời hạn giao hàng
    private String deliveryUnit; // thời hạn giao hàng
    private String mileStone; // mốc thời gian
    private Integer validContract;
    private String validContractUnit;
    private Integer paymentTime; // số lần thanh toán
    private String warehouse; // kho nhập
    private String needDocument;
    private String incontermType; // kho nhập
    private String incontermVersion; // kho nhập
    private String locationRecieve; // kho nhập
    private String contactWareHouse; // kho nhập

    //chi tiết điều khoản thanh toán
    private String paymentDetail;
    private String contractState;
    private List<SingleContractItem> items;
    private BigDecimal plus;
    private BigDecimal vat;
    private BigDecimal total;
    private Boolean active;
    private Boolean confirm;
    private String syncStatus;
    private String syncStatusPO;

    //thêm đối tượng tham chiếu
    private String referenceId;
    private Long relatedContractsId; //id từ CRM
    private Long purchaseRequestId;
    private String prCode;
    private String prName;

    //truong bo sung moi
    private String emailA;
    private String emailB;
    private String authorNumberB;
    private String authorDateB;
    private String deadlineSubmitContract;
    private String formContractPerformanceGuarantee;
    private String validity;
    private String repaymentPeriod;
    private String requiredInspection;
    private String requiredInsurance;
    private String requiredWarranty;
    private String timeResolveDisputes;
    private String disputeResolutionMechanism;
    private String otherContent;
    private List<SingleContractDecision> decisions;

    private Long processInstanceId;
    private String state;

    @Schema(description = "Workflow Config")
    @Builder.Default
    Map<String, Object> workflowConfig = new HashMap<>();

    public void buildConfigWorkflow() {
        if (workflowConfig == null) {
            workflowConfig = new HashMap<>();
        }
        workflowConfig.put("refApp", Constants.APPLICATION);
        workflowConfig.put("refEntity", Constants.Entity.single_contract.getValue());
        workflowConfig.put("refType", Constants.Entity.single_contract.getValue());
        workflowConfig.put("refId", getId());
    }

    public List<PaymentTermDetail> getPaymentDetail() {
        try {
            if (this.paymentDetail == null) {
                return null;
            }
            return Arrays.asList(new Gson().fromJson(this.paymentDetail, PaymentTermDetail[].class));
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }
}
