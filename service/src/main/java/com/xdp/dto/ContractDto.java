package com.xdp.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.xdp.model.ContractItem;
import com.xdp.utils.constant.Constants;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
public class ContractDto {
    private Long id;

    //----------------------------------thong tin chung--------------------------------------------------------
    private String referenceObjectType;        // Loại đổi tượng tham chieeus
//    @NotBlank
    private String referenceObjectId;        // Bản ghi đối tượng tham chiếu
    private String contractType;        // Loại hợp đồng (ví dụ: mua sắm, xây dựng...)
    private String contractNumber;      // Số hợp đồng
    private String contractName;        // Tên hợp đồng
    private String biddingPackageId;    // Id-Tên gói thầu
    private String biddingPackageCode;    // Id-Tên gói thầu
//    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private Instant effectiveDate;         // Ngày hiệu lực
//    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private Instant expirationDate;        // Ngày hết hiệu lực
    private String contractDuration;    // Thời gian thực hiện hợp đồng
    private String notes;                // Ghi chú

    //---------------------------------Thong tin ben A-----------------------------------------
    @NotNull
    private Long orgId;             // Tên công ty
    private String orgTaxCode; // mã số thuế
    private String orgAddress;
    private String orgEmail;
    private String orgPhone;
    private String orgFax;
    private Long orgBankId;              // Ngân hàng
    private String orgBankAccountNumber;   // Số tài khoản
    private String orgAuthorizationNo;     // Theo uỷ quyền số
    private String orgRepresentative;     // Người đại diện
    private String orgPosition;     // Chức vụ
//    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private Instant orgAuthorizationDate;     // Ngày uỷ quyền

    //---------------------------------Thong tin ben B-----------------------------------------
    @NotEmpty
    private String vendorId;         // Tên công ty
    private String vendorTaxCode;
    private String vendorAddress;
    private String vendorEmail;
    private String vendorPhone;
    private String vendorFax;
    private Long vendorBankId;              // Ngân hàng
    private String vendorBankAccountNumber;   // Số tài khoản
    private String vendorAuthorizationNo;     // Theo uỷ quyền số
    private String vendorRepresentative;     // Người đại diện
    private String vendorPosition;     // Chức vụ
//    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private Instant vendorAuthorizationDate;     // Ngày uỷ quyền

    //---------------------------------THong tin thanh toan--------------------------------------
    private String paymentTotal;      // tổng giá trị hợp đồng
    private String paymentMethod;      //hinh thuc thanh toan
    private Integer paymentTimes;       //so lan thanh toan
    @NotEmpty
    List<ContractPaymentItemDto> contractPaymentItemDtos;
    //---------------------------------Pham vi cong viec-----------------------------------------
    @NotEmpty
    List<ContractItemDto> contractItems;

    //---------------------------------Thong tin bao dam hop dong--------------------------------
    private Boolean hasGuaranteeContract; // Hợp đồng thực hiện đảm bảo (true nếu có, false nếu không)
    private String guaranteeSubmissionDeadline; // Thời hạn nộp bảo đảm thực hiện hợp đồng
    private String guaranteeForm; // Hình thức đảm bảo thực hiện hợp đồng (ví dụ: ký quỹ, thư bảo lãnh...)
    private BigDecimal guaranteePercentage; // Tỷ lệ bảo đảm thực hiện hợp đồng (%)
    private String guaranteeEffectiveness; // Hiệu lực của bảo đảm thực hiện hợp đồng (ví dụ: từ ngày... đến ngày...)
    private String guaranteeReturnDeadline; // Thời hạn hoàn trả bảo đảm thực hiện hợp đồng

    //-------------------------------Cac yeu cau khac-------------------------------------------
    private String deliveryRequirement; // Yêu cầu khi giao hàng
    private String transportationRequirement; // Yêu cầu về vận chuyển hàng hóa
    private String inspectionRequirement; // Yêu cầu về kiểm tra, nghiệm thu hàng hóa
    private String insuranceRequirement; // Yêu cầu về bảo hiểm hàng hóa
    private String warrantyRequirement; // Yêu cầu về bảo hành hàng hóa
    private String disputeResolutionTime; // Thời gian giải quyết tranh chấp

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
        workflowConfig.put("refEntity", Constants.Entity.contract.getValue());
        workflowConfig.put("refType", Constants.Entity.contract.getValue());
        workflowConfig.put("refId", getId());
    }
}
