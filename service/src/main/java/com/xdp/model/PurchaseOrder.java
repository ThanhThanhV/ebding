package com.xdp.model;

import com.xdp.dto.PurchaseOrderDTO;
import com.xdp.lib.models.PersistableEntity;
import com.xdp.workflow.sdk.model.WorkflowProcess;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "purchase-order")
@SQLDelete(sql = "UPDATE {h-schema}purchase-order  SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class PurchaseOrder extends PersistableEntity<Long> implements WorkflowProcess {
    @Id
    @GenericGenerator(name = "id",strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
    private Long id;
    private String purchaseOrderCode;
    private String referenceId;
    private String referenceItemId;
    private String orderTypeId;
    private Date orderDate;
    private String vendorId;
    private String termId;
    private String currencyId;
    private String inChargeUserId;
    private String purchaseOrderName;
    private String description;
    private String state;

//    private Long documentTypeId;
//    private Integer objectType;
//    private Long refId;
//    private Long orderTypeId;
//    private Integer purchaseOrderStageId;
//    private Date documentDate;
//    private Date pricingDate;
//    private BigDecimal exchangeRate;
//    private Long requesterId;
//    private Long responsibleId;
//    private BigDecimal localTotalPrice;
//    private BigDecimal transactionTotalPrice;
//    private BigDecimal invoiceAmount;
//    private BigDecimal paidAmount;
//    private Long poRef;
//    private Boolean isReturn;

    //progress
    private Long processInstanceId;
    private String poState;

    public static PurchaseOrder of(PurchaseOrderDTO request){
        return PurchaseOrder.builder()
                .purchaseOrderCode(request.getPurchaseOrderCode())
//                .purchaseOrderName(request.getPurchaseOrderName())
//                .documentTypeId(request.getDocumentTypeId())
//                .objectType(request.getObjectType())
//                .refId(request.getRefId())
//                .orderTypeId(request.getOrderTypeId())
//                .purchaseOrderStageId(request.getPurchaseOrderStageId())
                .orderDate(request.getOrderDate())
//                .documentDate(request.getDocumentDate())
//                .vendorId(request.getVendorId())
//                .termId(request.getTermId())
//                .pricingDate(request.getPricingDate())
//                .currencyId(request.getCurrencyId())
//                .exchangeRate(request.getExchangeRate())
//                .requesterId(request.getRequesterId())
//                .responsibleId(request.getResponsibleId())
                .description(request.getDescription())
//                .localTotalPrice(request.getLocalTotalPrice())
//                .transactionTotalPrice(request.getTransactionTotalPrice())
                .processInstanceId(request.getProcessInstanceId())
                .state(request.getState())
                .build();
    }
    public PurchaseOrderDTO toDto(PurchaseOrder request, List<PurchaseOrderItem> purchaseOrderItemList){
        return PurchaseOrderDTO.builder()

                .id(request.getId())
                .status(request.getStatus())

                .purchaseOrderCode(request.getPurchaseOrderCode())
//                .purchaseOrderName(request.getPurchaseOrderName())
//                .documentTypeId(request.getDocumentTypeId())
//                .objectType(request.getObjectType())
//                .refId(request.getRefId())
//                .orderTypeId(request.getOrderTypeId())
//                .purchaseOrderStageId(request.getPurchaseOrderStageId())
//                .orderDate(request.getOrderDate())
//                .documentDate(request.getDocumentDate())
//                .vendorId(request.getVendorId())
//                .termId(request.getTermId())
//                .pricingDate(request.getPricingDate())
//                .currencyId(request.getCurrencyId())
//                .exchangeRate(request.getExchangeRate())
//                .requesterId(request.getRequesterId())
//                .responsibleId(request.getResponsibleId())
//                .description(request.getDescription())
//                .localTotalPrice(request.getLocalTotalPrice())
//                .transactionTotalPrice(request.getTransactionTotalPrice())
                .processInstanceId(request.getProcessInstanceId())
                .purchaseOrderItemList(purchaseOrderItemList)
                .state(request.getState())
                .poState(request.getPoState())
                .build();
    }
}
