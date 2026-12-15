package com.xdp.model;

import com.xdp.dto.InvoiceItemDto;
import com.xdp.lib.annotation.IdSnowflake;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class InvoiceItem extends ExPersistableEntity<Long> implements ShoppingSectorAware {
    @Id
    @IdSnowflake
    @GeneratedValue(generator = "id")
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

    private Long shoppingSectorId;

    @Override
    public String shoppingSectorItemCode() {
        return purchaseOrderItemCode;
    }

    public InvoiceItemDto toDto(InvoiceItem invoiceitem) {
        InvoiceItemDto dto = InvoiceItemDto.builder()
                .id(invoiceitem.getId())
                .invoiceItemName(invoiceitem.getInvoiceItemName())
                .unitOfMeasurement(invoiceitem.getUnitOfMeasurement())
                .quantity(invoiceitem.getQuantity())
                .itemPrice(invoiceitem.getItemPrice())
                .taxPercent(invoiceitem.getTaxPercent())
                .totalAmount(invoiceitem.getTotalAmount())
                .invoiceId(invoiceitem.getId())  // Assuming `invoice` is passed and has an `id` field.
                .commitmentItemCode(invoiceitem.getCommitmentItemCode())
                .integrationKey(invoiceitem.getIntegrationKey())
                .budgetTransactionId(invoiceitem.getBudgetTransactionId())
                .purchaseOrderItemCode(invoiceitem.getPurchaseOrderItemCode())
                .requestUnitCode(invoiceitem.getRequestUnitCode())
                .fundCode(invoiceitem.getFundCode())
                .currencyCode(invoiceitem.getCurrencyCode())
                .poCode(invoiceitem.getPoCode())
                .refTransactionType(invoiceitem.getRefTransactionType())
                .refDocumentCode(invoiceitem.getRefDocumentCode())
                .prCode(invoiceitem.getPrCode())
                .build();

        return dto;
    }

}
