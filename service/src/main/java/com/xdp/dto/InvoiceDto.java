package com.xdp.dto;

import com.xdp.model.InvoiceItem;
import com.xdp.utils.constant.Constants;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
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
public class InvoiceDto {
    private Long id;
    private String contractId;
//    private String purchaseRequisitionId;
    private String vendorId;
    private String purchaseRequisitionId;
    private Long purchaseOrderId;
    private String purchaseOrderCode;
    private String invoiceCode;
    private String invoiceName;
    private String invoiceNumber;
    private Instant issueDate;
    private String currencyCode;
    private BigDecimal totalAmount;

    private BigDecimal totalItemsAmount;
    private BigDecimal totalTaxAmount;
    private BigDecimal totalPaymentAmount;
    private BigDecimal actualAmountToPay;

    //infor from paymentInfor
    private Instant actualPaymentDate;
    private BigDecimal remainingBalance;
    private String paymentDescription;
    private String note;

    //retation
    private Long paymentInforId;
    List<InvoiceItem> invoiceItemListDto;

    //fm
    private String fundCode;
    private String requestUnitCode;
    private Long budgetSpendingId;

    private String symbol; // Ký hiệu hóa đơn
    private String electronicPath; // Đường dẫn hóa đơn điện tử
    private String lookupCode; // Mã tra cứu hóa đơn điện tử
    private Long processInstanceId;
    private String state;

    private String createBy;
    private String updateBy;
    private Instant createDate;
    private Instant modifiedDate;

    @Schema(description = "Workflow Config")
    @Builder.Default
    Map<String, Object> workflowConfig = new HashMap<>();

    public void buildConfigWorkflow() {
        if (workflowConfig == null) {
            workflowConfig = new HashMap<>();
        }
        workflowConfig.put("refApp", Constants.APPLICATION);
        workflowConfig.put("refEntity", Constants.Entity.invoice.getValue());
        workflowConfig.put("refType", Constants.Entity.invoice.getValue());
        workflowConfig.put("refId", getId());
    }
}
