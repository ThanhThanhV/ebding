package com.xdp.model;

import com.xdp.lib.models.PersistableEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;
import java.math.BigDecimal;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "purchase_requisition_item")
public class PurchaseRequisitionItem extends PersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String purchaseRequisitionId;
    private String materialCode;
    private String materialName;
    private String partNumber;
    private String manufacturer;
    private String specifications;
    private Integer quantity;
    private String unit;
    private BigDecimal valuationPrice;
    private String currencyCode;
    private BigDecimal taxAmount;
    private BigDecimal totalAmount;
    private String equivalentManufacturer;
    private String purpose;
    private String remark;
    private BigDecimal pricePerUnit;
    private BigDecimal preTaxAmount;
    private Integer perUnit;
    private String itemNumber;
    private String prNumber;
}
