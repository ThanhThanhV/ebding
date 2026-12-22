package com.xdp.model;

import com.xdp.event.AuditTrailListener;
import com.xdp.lib.models.PersistableEntity;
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
@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "purchase_requisition_item")
@SQLDelete(sql = "UPDATE {h-schema}purchase_requisition_item  SET status = 0 WHERE id=? AND version = ?")
@SQLRestriction("status <> 0")
public class PurchaseRequisitionItem extends ExPersistableEntity<String> implements ShoppingSectorAware {

    @Id
    @GeneratedValue
    @UuidGenerator
    private String id;
    private String purchaseRequisitionId;
    private String materialCode;
    @Column(columnDefinition = "text")
    private String materialName;
    private String partNumber;
    private String manufacturer;
    @Column(columnDefinition = "text")
    private String specifications;
    private BigDecimal quantity;
    private String unit;
    private BigDecimal valuationPrice;
    private String currencyCode;
    private BigDecimal taxAmount;
    private BigDecimal totalAmount;
    private String equivalentManufacturer;
    @Column(columnDefinition = "varchar(255)")
    private String purpose;
    @Column(columnDefinition = "text")
    private String remark;
    private BigDecimal pricePerUnit;
    private BigDecimal preTaxAmount;
    private BigDecimal perUnit;
    private String itemNumber;
    private String prNumber;
    private String divisionRefNo;
    private String statusItem;
    //update
    private String biddingPacketId;
    private String biddingPacketName;
    private Long refId;

    @Column
    private Long shoppingSectorId;

    /** Id dòng YCMS (procurement_request_item.id) mà dòng này được chép ra — nối dòng gói mua sắm về dòng YCMS. */
    @Column
    private Long procurementRequestItemId;

    @Override
    public String shoppingSectorItemCode() {
        return materialCode;
    }
    public PurchaseRequisitionItem convertPurchaseRequisitionItem(ProcurementRequestItem procurementRequestItem , PurchaseRequisition purchaseRequisition){
        return PurchaseRequisitionItem.builder()
                .purchaseRequisitionId(purchaseRequisition.getId())
                .specifications(procurementRequestItem.getItemSpec())
                .materialCode(procurementRequestItem.getItemCode())
                .shoppingSectorId(procurementRequestItem.getShoppingSectorId())
                .itemNumber(procurementRequestItem.getItemCode())
                .divisionRefNo(purchaseRequisition.getPrNumber())
                .materialName(procurementRequestItem.getItemName())
                .unit(procurementRequestItem.getItemUnit())
                .taxAmount(procurementRequestItem.getTax())
                .quantity(procurementRequestItem.getItemQuantity())
                .pricePerUnit(procurementRequestItem.getItemPrice())
                .totalAmount(procurementRequestItem.getItemTotal())
                .createBy(procurementRequestItem.getCreateBy())
                .updateBy(procurementRequestItem.getUpdateBy())
                .status(procurementRequestItem.getStatus())
                .companyId(procurementRequestItem.getCompanyId())
                .refId(procurementRequestItem.getRefId())
                .procurementRequestItemId(procurementRequestItem.getId())
                .build();
    }

    @Override
    public String getAuditParentRefKey() {
        return this.getPurchaseRequisitionId();
    }
}
