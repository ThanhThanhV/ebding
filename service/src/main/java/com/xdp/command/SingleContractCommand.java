package com.xdp.command;

import com.xdp.dto.PaymentTermDetail;
import com.xdp.model.SingleContractDecision;
import com.xdp.model.SingleContractItem;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Set;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class SingleContractCommand implements Serializable {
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
    //    hình thức lựa chọn nhà thầu
    private String biddingType;

    //    phương thức lựa chọn nhà thầu
    private String vendorSelectionMethod;
    private String requestUnit;
    private List<String> partCode;
    //bên A
    private String companyNameA;
    private String addressA;
    private String pronounceA; // danh xưng
    private String representA; // đại diện
    private String userNameA; // đại diện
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
    private String addressB;
    private String representB; // đại diện
    private String phoneNumberB;
    private String roleB;
    private String faxB;
    private String bankNumberB;
    private String bankB;
    private String bankBranchB;
    private String bankOwner;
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
    private String incontermType; // kho nhập
    private String incontermVersion; // kho nhập
    private String locationRecieve; // kho nhập
    private String contactWareHouse; // kho nhập
    private String needDocument;
    private String vendorCode;
    private String versionBidding;

    //truong bo sung
    @NotNull
    private String emailA;
    @NotNull
    private String emailB;
    @NotNull
    private String authorNumberB;
    @NotNull
    private String authorDateB;
    @NotNull
    private String deadlineSubmitContract;
    @NotNull
    private String formContractPerformanceGuarantee;
    @NotNull
    private String validity;
    @NotNull
    private String repaymentPeriod;
    @NotNull
    private String requiredInspection;
    @NotNull
    private String requiredInsurance;
    @NotNull
    private String requiredWarranty;
    @NotNull
    private String timeResolveDisputes;
    @NotNull
    private String disputeResolutionMechanism;
    @NotNull
    private String otherContent;

    //thêm đối tượng tham chiếu
    private String referenceId;
    private Long relatedContractsId; //id từ CRM
    private Long purchaseRequestId;

    //chi tiết điều khoản thanh toán
    private List<PaymentTermDetail> paymentDetail;
    private List<SingleContractItem> items;
    private List<SingleContractDecision> decisions;
}
