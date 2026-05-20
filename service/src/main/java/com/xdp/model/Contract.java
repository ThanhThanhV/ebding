package com.xdp.model;

import com.xdp.dto.ContractDto;
import com.xdp.event.ChangeBidStateListener;
import com.xdp.lib.annotation.IdSnowflake;
import com.xdp.workflow.sdk.model.WorkflowProcess;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.math.BigDecimal;
import java.time.Instant;

@EntityListeners(ChangeBidStateListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "contract")
@SQLDelete(sql = "UPDATE {h-schema}contract  SET status = 0 WHERE id=? AND version = ?")
@SQLRestriction("status <> 0")
public class Contract extends ExPersistableEntity<Long> implements WorkflowProcess {
    @Id
    @IdSnowflake
    @GeneratedValue(generator = "id")
    private Long id;

    //----------------------------------thong tin chung--------------------------------------------------------
    private String referenceObjectType;
    private String referenceObjectId;
    private String contractType;        // Loại hợp đồng (ví dụ: mua sắm, xây dựng...)
    private String contractNumber;      // Số hợp đồng
    private String contractName;        // Tên hợp đồng
    private String biddingPackageId;    // Id-Tên gói thầu
    private String biddingPackageCode;    // Id-Tên gói thầu
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant effectiveDate;         // Ngày hiệu lực
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant expirationDate;        // Ngày hết hiệu lực
    private String contractDuration;    // Thời gian thực hiện hợp đồng
    private String notes;                // Ghi chú

    //---------------------------------Thong tin ben A-----------------------------------------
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
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant orgAuthorizationDate;     // Ngày uỷ quyền

    //---------------------------------Thong tin ben B-----------------------------------------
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
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant vendorAuthorizationDate;     // Ngày uỷ quyền

    //---------------------------------THong tin thanh toan--------------------------------------
    private String paymentTotal;      // tổng giá trị hợp đồng
    private String paymentMethod;      //hinh thuc thanh toan
    private Integer paymentTimes;       //so lan thanh toan
    //ListPayment

    //---------------------------------Pham vi cong viec-----------------------------------------
    //List<Item>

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
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant DeliverTerm;

    private Long processInstanceId;
    private String state;

    public static ContractDto toDTO(Long cid, String uid, Contract contract) {
        return ContractDto.builder()
                .id(contract.getId())
                .contractType(contract.getContractType())
                .contractNumber(contract.getContractNumber())
                .contractName(contract.getContractName())
                .biddingPackageId(contract.getBiddingPackageId())
                .biddingPackageCode(contract.getBiddingPackageCode())
                .effectiveDate(contract.getEffectiveDate())
                .expirationDate(contract.getExpirationDate())
                .paymentTotal(contract.getPaymentTotal())
                .contractDuration(contract.getContractDuration())
                .referenceObjectType(contract.getReferenceObjectType())
                .referenceObjectId(contract.getReferenceObjectId())
                .notes(contract.getNotes())

                // Thông tin bên A
                .orgId(contract.getOrgId())
                .orgTaxCode(contract.getOrgTaxCode())
                .orgAddress(contract.getOrgAddress())
                .orgEmail(contract.getOrgEmail())
                .orgPhone(contract.getOrgPhone())
                .orgFax(contract.getOrgFax())
                .orgBankId(contract.getOrgBankId())
                .orgBankAccountNumber(contract.getOrgBankAccountNumber())
                .orgAuthorizationNo(contract.getOrgAuthorizationNo())
                .orgRepresentative(contract.getOrgRepresentative())
                .orgAuthorizationDate(contract.getOrgAuthorizationDate())
                .orgPosition(contract.getOrgPosition())

                // Thông tin bên B
                .vendorId(contract.getVendorId())
                .vendorTaxCode(contract.getVendorTaxCode())
                .vendorAddress(contract.getVendorAddress())
                .vendorEmail(contract.getVendorEmail())
                .vendorPhone(contract.getVendorPhone())
                .vendorFax(contract.getVendorFax())
                .vendorPosition(contract.getVendorPosition())
                .vendorAuthorizationDate(contract.getVendorAuthorizationDate())
                .vendorAuthorizationNo(contract.getVendorAuthorizationNo())
                .vendorBankAccountNumber(contract.getVendorBankAccountNumber())
                .vendorRepresentative(contract.getVendorRepresentative())
                .vendorBankId(contract.getVendorBankId())
                // Thông tin thanh toán
                .paymentTotal(contract.getPaymentTotal())
                .paymentMethod(contract.getPaymentMethod())
                .paymentTimes(contract.getPaymentTimes())

                // Thông tin bảo đảm hợp đồng
                .hasGuaranteeContract(contract.getHasGuaranteeContract())
                .guaranteeSubmissionDeadline(contract.getGuaranteeSubmissionDeadline())
                .guaranteeForm(contract.getGuaranteeForm())
                .guaranteePercentage(contract.getGuaranteePercentage())
                .guaranteeEffectiveness(contract.getGuaranteeEffectiveness())
                .guaranteeReturnDeadline(contract.getGuaranteeReturnDeadline())

                // Yêu cầu khác
                .deliveryRequirement(contract.getDeliveryRequirement())
                .transportationRequirement(contract.getTransportationRequirement())
                .inspectionRequirement(contract.getInspectionRequirement())
                .insuranceRequirement(contract.getInsuranceRequirement())
                .warrantyRequirement(contract.getWarrantyRequirement())
                .disputeResolutionTime(contract.getDisputeResolutionTime())

                // Có thể thêm cid, uid nếu cần trong DTO
                .state(contract.getState())
                .processInstanceId(contract.getProcessInstanceId())
                .build();
    }

    public static Contract of(Long cid, String uid, ContractDto contract) {
        return Contract.builder()
                .id(contract.getId())
                .contractType(contract.getContractType())
                .contractNumber(contract.getContractNumber())
                .paymentTotal(contract.getPaymentTotal())
                .contractName(contract.getContractName())
                .biddingPackageId(contract.getBiddingPackageId())
                .biddingPackageCode(contract.getBiddingPackageCode())
                .effectiveDate(contract.getEffectiveDate())
                .expirationDate(contract.getExpirationDate())
                .contractDuration(contract.getContractDuration())
                .referenceObjectId(contract.getReferenceObjectId())
                .referenceObjectType(contract.getReferenceObjectType())
                .notes(contract.getNotes())

                // Thông tin bên A
                .orgId(contract.getOrgId())
                .orgTaxCode(contract.getOrgTaxCode())
                .orgAddress(contract.getOrgAddress())
                .orgEmail(contract.getOrgEmail())
                .orgPhone(contract.getOrgPhone())
                .orgFax(contract.getOrgFax())
                .orgBankId(contract.getOrgBankId())
                .orgBankAccountNumber(contract.getOrgBankAccountNumber())
                .orgAuthorizationNo(contract.getOrgAuthorizationNo())
                .orgRepresentative(contract.getOrgRepresentative())
                .orgAuthorizationDate(contract.getOrgAuthorizationDate())
                .orgPosition(contract.getOrgPosition())

                // Thông tin bên B
                .vendorId(contract.getVendorId())
                .vendorTaxCode(contract.getVendorTaxCode())
                .vendorAddress(contract.getVendorAddress())
                .vendorEmail(contract.getVendorEmail())
                .vendorPhone(contract.getVendorPhone())
                .vendorFax(contract.getVendorFax())
                .vendorPosition(contract.getVendorPosition())
                .vendorAuthorizationDate(contract.getVendorAuthorizationDate())
                .vendorAuthorizationNo(contract.getVendorAuthorizationNo())
                .vendorBankAccountNumber(contract.getVendorBankAccountNumber())
                .vendorRepresentative(contract.getVendorRepresentative())
                .vendorBankId(contract.getVendorBankId())

                // Thông tin thanh toán
                .paymentTotal(contract.getPaymentTotal())
                .paymentMethod(contract.getPaymentMethod())
                .paymentTimes(contract.getPaymentTimes())

                // Thông tin bảo đảm hợp đồng
                .hasGuaranteeContract(contract.getHasGuaranteeContract())
                .guaranteeSubmissionDeadline(contract.getGuaranteeSubmissionDeadline())
                .guaranteeForm(contract.getGuaranteeForm())
                .guaranteePercentage(contract.getGuaranteePercentage())
                .guaranteeEffectiveness(contract.getGuaranteeEffectiveness())
                .guaranteeReturnDeadline(contract.getGuaranteeReturnDeadline())

                // Yêu cầu khác
                .deliveryRequirement(contract.getDeliveryRequirement())
                .transportationRequirement(contract.getTransportationRequirement())
                .inspectionRequirement(contract.getInspectionRequirement())
                .insuranceRequirement(contract.getInsuranceRequirement())
                .warrantyRequirement(contract.getWarrantyRequirement())
                .disputeResolutionTime(contract.getDisputeResolutionTime())

                // Có thể thêm cid, uid nếu cần trong DTO
                .state(contract.getState() == null ? "INIT" : contract.getState())
                .processInstanceId(contract.getProcessInstanceId())
                .companyId(cid)
                .createBy(uid)
                .build();
    }

}
