package com.xdp.model;

import com.xdp.lib.models.PersistableEntity;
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

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class PurchaseOrderItem extends PersistableEntity<Long> {
    @Id
    @GenericGenerator(name = "id",strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
    private Long id;
    private String purchaseOrderItemCode;
    private String itemGroupId;
    private Integer quantity;
    private String unitId;
    private BigDecimal unitPrice;
    private BigDecimal discount;
    private BigDecimal discountAmount;
    private BigDecimal preTaxPrice;
    private BigDecimal tax;
    private BigDecimal totalAmount;
    private BigDecimal tolerance;
    private BigDecimal quantityInStock;
    private BigDecimal quantityOnInvoice;

    private Long purchaseOrderId;
    private String description;

    private String requestUnitCode;
    private String fundCode;
    private Long budgetTransactionId;
    private String commitmentItemCode;
    private String integrationKey;
    private String currencyCode;
    private String prCode;
    private String refTransactionType;
    private String refDocumentCode;
    private Long refId;

}
