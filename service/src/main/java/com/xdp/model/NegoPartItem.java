package com.xdp.model;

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

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "nego_part_item")
@SQLDelete(sql = "UPDATE {h-schema}nego_part  SET status = 0 WHERE uuid=? AND version = ?")
@Where(clause = "status <> 0")
public class NegoPartItem extends ExPersistableEntity<Long>{
    @Id
    @GenericGenerator(name = "id", strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
    private Long id;
    private String materialCode;
    private String materialName;
    private String prNumber;
    private String specifications;
    private String partNo;
    private String manufacturer;
    private String equivalentManufacturer;
    private Integer quantity;
    private Integer maxQuantity;
    private String unit;
    private Long valuationPrice;
    private String currencyCode;
    private Long netPrice;
    private Long taxAmount;
    private Long totalAmount;
    private String purpose;
    private String remark;
    private String biddingPackageCode;
    private String itemNumber;
    private String divisionRefNo;
    private String partCode;
    private String vendorSelectionPlanId;
    private String prItemId;
    private Long pricePerUnit;
    private Integer status;
//    private Integer version;
    private String state;
    private Long newPricePerItem;
    private Long priceQuotation;
    private Long preAmount;
    private Long salePrice;
    private Long tax;
    private Long NegoPartId;
}
