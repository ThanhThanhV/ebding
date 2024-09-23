package com.xdp.model;

import com.xdp.dto.ProcurementRequestDto;
import com.xdp.event.AuditTrailListener;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.Date;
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
@Where(clause="status <> 0")
public class PurchaseRequisition extends ExPersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
//    so don hang
    @Column(columnDefinition = "varchar(255)")
    private String divisionRefNo;
//    ma don hang
    private String prNumber;
    @Column(columnDefinition = "varchar(255)")
    private String name;
//    ngay yêu cầu
    private Date requestDate;
//    loại đơn hàng
    private String prType;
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
    private Date approvedDate;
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
    private Date estimatedApplyPlan;
    private BigDecimal estimatedReleasedNumber;
    private String estimator;
    private String costEstStatus;
    private Date costEstRequestReceiving;
    private Date costEstRequestCompleting;
    private Date costEstUpdate;
    //    exchange rate information
    private BigDecimal exchangeRate;
    // ngày tỷ giá
    private Date exchangeRateDate;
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
    private Date costEstimateSigning; // ngày kí dự toán
    private Date executedDatePC;
    private String currencyCode;
    private String costEstimateProcessing;
    private Long grantGroupId; // nhóm quyền
    @Column(columnDefinition = "varchar(1000)")
    private String biddingPackageCodes; // sample = ;GT-123;GT-456;

    private Date purchaseRequisitionCreateDate;
    private String purchaseRequisitionUserCreateId;
    private String biddingPackageId;
    private String biddingPackageCode;
    private String biddingPackageName;
    public PurchaseRequisitionDto toDto(PurchaseRequisition purchaseRequisition){
        return PurchaseRequisitionDto.builder()
                .id(purchaseRequisition.getId())
                .prNumber(purchaseRequisition.getPrNumber())
                .name(purchaseRequisition.getName())
                .purchaseRequisitionCreateDate(purchaseRequisition.getPurchaseRequisitionCreateDate())
                .purchaseRequisitionUserCreateId(purchaseRequisition.getPurchaseRequisitionUserCreateId())
                .biddingPackageId(purchaseRequisition.getBiddingPackageId())
                .biddingPackageName(purchaseRequisition.getBiddingPackageName())
                .biddingPackageCode(purchaseRequisition.getBiddingPackageCode())
                .build();
    }

    private String capitalSource;
    private Long procurementRequestId;


    public PurchaseRequisition convertPurchaseRequisition(ProcurementRequest procurementRequest){
        return PurchaseRequisition.builder()
                .prNumber(procurementRequest.getPrCode())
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
                .createBy(procurementRequest.getCreateBy())
                .createDate(procurementRequest.getCreateDate())
                .updateBy(procurementRequest.getUpdateBy())
                .build();
    }
}
