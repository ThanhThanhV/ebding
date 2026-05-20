package com.xdp.model;

import com.xdp.dto.ProcurementRequestDto;
import com.xdp.dto.PurchaseRequisitionDto;
import com.xdp.event.AuditTrailListener;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "purchase_requisition")
@SQLDelete(sql = "UPDATE {h-schema}purchase_requisition  SET status = 0 WHERE id=? AND version = ?")
//@SQLRestriction("status <> 0")
public class PurchaseRequisition extends ExPersistableEntity<String> {
    @Id

        @GeneratedValue
    @UuidGenerator
    private String id;
//    so don hang
    @Column(columnDefinition = "varchar(255)")
    private String divisionRefNo;
//    ma don hang
    private String prNumber;
    @Column(columnDefinition = "varchar(255)")
    private String name;
//    ngay yêu cầu
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant requestDate;
//    loại đơn hàng
    private String prType;
    //loại yêu cầu mua sắm
    private Integer procurementType;
//    mức độ ưu tiên
    private String priority;
//    đơn vị yêu cầu
    private String requesterUnit;
//    người yêu cầu
    private String requester;
    private String requesterEmail;
    private String requesterUid;
    private String actor;
//    người mua hàng
    private String buyer;
    private String buyerEmail;
    private String buyerUid;
    private String departmentLeader;
    private String departmentLeaderEmail;
    private String departmentLeaderUid;
    private String state;
    private BigDecimal durationOfContract;
    private Instant approvedDate;
//    nguồn tài chính
    @Column(columnDefinition = "varchar(4000)")
    private String financialSources;
//    mục đính
    @Column(columnDefinition = "text")
    private String purpose;
    @Column(columnDefinition = "text")
    private String baseProposition;
    @Column(columnDefinition = "varchar(255)")
    private String necessaryDocument;
    //    cost estimate information
    private BigDecimal estimatedAmount;
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant estimatedApplyPlan;
    private BigDecimal estimatedReleasedNumber;
    private String estimator;
    private String costEstStatus;
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant costEstRequestReceiving;
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant costEstRequestCompleting;
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant costEstUpdate;
    //    exchange rate information
    private BigDecimal exchangeRate;
    // ngày tỷ giá
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant exchangeRateDate;
    @Column(columnDefinition = "varchar(4000)")
    private String remark;
    //    tax information
    private BigDecimal totalBaseAmount;
    private BigDecimal preTaxTotal;
    private String logisticTaxCode;
    private BigDecimal taxPercentage;
    private BigDecimal taxTotal;
    private BigDecimal generalTaxAmount;
    private BigDecimal logisticCostAmount;
    private String contractType;
    @Column(columnDefinition = "text")
    private String generalComment;
    private String processState;
    private String costEstimateRefNo; // số bảng dự toán
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant costEstimateSigning; // ngày kí dự toán
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant executedDatePC;
    private String currencyCode;
    private String costEstimateProcessing;
    private Long grantGroupId; // nhóm quyền
    @Column(columnDefinition = "varchar(1000)")
    private String biddingPackageCodes; // sample = ;GT-123;GT-456;
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant purchaseRequisitionCreateDate;
    private String purchaseRequisitionUserCreateId;
    private String biddingPackageId;

    private String capitalSource;
    private Long procurementRequestId;

    public PurchaseRequisitionDto toDto(PurchaseRequisition purchaseRequisition){
        return PurchaseRequisitionDto.builder()
                .id(purchaseRequisition.getId())
                .prNumber(purchaseRequisition.getPrNumber())
                .name(purchaseRequisition.getName())
                .purchaseRequisitionCreateDate(purchaseRequisition.getPurchaseRequisitionCreateDate())
                .purchaseRequisitionCreateUserId(purchaseRequisition.getPurchaseRequisitionUserCreateId())
                .biddingPackageId(purchaseRequisition.getBiddingPackageId())
                .build();
    }



    public PurchaseRequisition convertPurchaseRequisition(ProcurementRequest procurementRequest , Long cid , String uid){
        return PurchaseRequisition.builder()
                .prNumber(procurementRequest.getPrCode())
                .divisionRefNo(procurementRequest.getPrCode())
                .name(procurementRequest.getPrName())
                .state(procurementRequest.getPrState())
                .priority(procurementRequest.getPriorityId())
                .prType(procurementRequest.getOrderTypeId())
                .capitalSource(procurementRequest.getCapitalSourceId())
                .requesterUnit(procurementRequest.getRequestUnitId())
                .requester(procurementRequest.getRequester())
                .purpose(procurementRequest.getNecessity())
                .procurementRequestId(procurementRequest.getId())
                .requestDate(procurementRequest.getStartDate())
                .status(procurementRequest.getStatus())
                .createBy(uid)
                .updateBy(uid)
                .companyId(cid)
                .build();
    }
}
