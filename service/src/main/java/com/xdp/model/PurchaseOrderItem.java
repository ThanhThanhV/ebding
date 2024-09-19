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
    private Long purchaseOrderId;
    private Integer indexItem;
    private Integer flow;
    private Long assetId;
    private Long segment01;
    private Long segment05;
    private Long segment07;
    private Long itemId;
    private Long centerId;
    private Long invOrganizationId;
    private Long unitId;
    private Long convertUnitId;
    private BigDecimal quantity;
    private BigDecimal listPriceQuantity;
    private BigDecimal listPrice;
    private BigDecimal discountPercent;
    private BigDecimal discount;
    private BigDecimal purchaseCost;
    private Long taxId;
    private BigDecimal localTotalPrice;
    private BigDecimal transactionTotalPrice;
    private BigDecimal tolerance;
    private BigDecimal onhandQuantity;
    private BigDecimal invoiceQuantity;
    private BigDecimal itemConvertUnitQuantity;
    private BigDecimal subListPrice;
    private BigDecimal subtotal;
    private Integer grQuantity;
    private Integer irQuantity;
    private BigDecimal irLocalAmount;
    private BigDecimal irBaseAmount;
    private BigDecimal irTaxMount;
    private Long poRefDetail;
    private BigDecimal subListLocalPrice;
}
