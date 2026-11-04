package com.xdp.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.xdp.model.PurchaseOrderItem;
import com.xdp.utils.constant.Constants;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@SuperBuilder
@NoArgsConstructor
//@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class PurchaseOrderDTO {
    private Long id;
    private String purchaseOrderCode;
    private String referenceId;
    private String referenceItemId;
    private String orderTypeId;
    private String statePurchaseOrder;
    private Instant orderDate;
    private String vendorId;
    private String vendorCode;
    private String term;
    private String inChargeUserId;
    private String purchaseOrderName;
    @Column(columnDefinition = "varchar(5000)")
    private String description;
    private String state;
    private Integer status;
    private BigDecimal orderValue;
    private BigDecimal exchangeRate;
    private String objectType;
    private String warrantyPeriod;
    //progress
    private Long processInstanceId;
    private String poState;
    private List<PurchaseOrderItem> purchaseOrderItemList;

    private Instant expectTransactionDate;


    private Long budgetSpendingId;
    private String requestUnitCode;
    private String requester;
    private String fundCode;

    private String createBy;
    private String updateBy;

    /** Đồng bộ PO mua hàng ERP — chỉ đọc, server bỏ qua giá trị client gửi lên. */
    private String erpPoCode;
    private Long erpPoId;
    private String erpSyncState;
    private String erpSyncMessage;
    private Instant erpSyncedAt;


    @Schema(description = "Workflow Config")
    @Builder.Default
    Map<String, Object> workflowConfig = new HashMap<>();

    public void buildConfigWorkflow() {
        if (workflowConfig == null) {
            workflowConfig = new HashMap<>();
        }
        workflowConfig.put("refApp", Constants.APPLICATION);
        workflowConfig.put("refEntity", Constants.Entity.purchase_order.getValue());
        workflowConfig.put("refType", Constants.Entity.purchase_order.getValue());
        workflowConfig.put("refId", getId());
    }
}

