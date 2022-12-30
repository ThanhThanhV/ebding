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
@Table(name = "vendor_selection_plan_item")
public class VendorSelectionPlanItem extends PersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String materialCode;
    private String materialName;
    private String prNumber;
    private String specification;
    private String partNo;
    private String manufacturer;
    private String equivalentManufacturer;
    private Integer quantity;
    private String unit;
    private BigDecimal valuationPrice;
    private String currencyCode;
    private BigDecimal netPrice;
    private BigDecimal taxAmount;
    private BigDecimal totalAmount;
    private String purpose;
    private String remark;
    private String biddingPackageCode;
    private String itemNumber;
    private String divisionRefNo;
    private String partNumber;
    private BigDecimal generalNetPrice;
    private BigDecimal generalTaxAmount;
    private BigDecimal generalTotalAmount;
}
