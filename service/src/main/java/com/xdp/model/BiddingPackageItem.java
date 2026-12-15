package com.xdp.model;

import com.xdp.event.AuditTrailListener;
import com.xdp.lib.models.PersistableEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import jakarta.persistence.*;
import java.math.BigDecimal;

@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "bidding_package_item")
@SQLDelete(sql = "UPDATE {h-schema}bidding_package_item SET status = 0 WHERE id=? AND version = ?")
@SQLRestriction("status <> 0")
public class BiddingPackageItem extends ExPersistableEntity<String> implements ShoppingSectorAware {
    @Id
    @GeneratedValue
    @UuidGenerator
    private String id;
    private String materialCode;
    @Column(columnDefinition = "varchar(4000)")
    private String materialName;
    private String prNumber;
    @Column(columnDefinition = "text")
    private String specifications;
    private String partNo;
    @Column(columnDefinition = "varchar(4000)")
    private String manufacturer;
    @Column(columnDefinition = "varchar(4000)")
    private String equivalentManufacturer;
    private BigDecimal quantity;
    private String unit;
    private BigDecimal valuationPrice;
    private String currencyCode;
    private BigDecimal netPrice;
    private BigDecimal taxAmount;
    private BigDecimal totalAmount;
    @Column(columnDefinition = "varchar(4000)")
    private String purpose;
    @Column(columnDefinition = "varchar(4000)")
    private String remark;
    private String biddingPackageCode;
    private String itemNumber;
    private String divisionRefNo;
    private String partCode; //phần
    private Long vendorSelectionPlanId; // id kế hoạch lựa chọn nhà thầu
    private String prItemId;
    private BigDecimal pricePerUnit;
    private BigDecimal pricePerUnitNew;
    private String description;
    private String state; // trạng thái, mặc định các trạng thái null: BiddingPackageItemEnum
    private Long refId; // id tham chiếu

    private Long shoppingSectorId;

    @Override
    public String shoppingSectorItemCode() {
        return materialCode;
    }

    @Override
    public String getAuditParentRefKey() {
        return this.getBiddingPackageCode();
    }
}
