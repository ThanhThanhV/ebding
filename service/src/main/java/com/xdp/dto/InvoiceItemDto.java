package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class InvoiceItemDto {
    private Long id;
    private String purchaseOrderItemCode;
    private String invoiceItemName;
    private String unitOfMeasurement;
    private Integer quantity;
    private BigDecimal itemPrice;
    private BigDecimal taxPercent;
    private BigDecimal totalAmount;

    //relation
    private Long invoiceId;

    //fm
    private String requestUnitCode;
    private String fundCode;
    private Long budgetTransactionId;
    private String commitmentItemCode;
    private String integrationKey;
    private String currencyCode;
    private String poCode;
    private String refTransactionType;
    private String refDocumentCode;
    private String prCode;
    private Long refId;
}
