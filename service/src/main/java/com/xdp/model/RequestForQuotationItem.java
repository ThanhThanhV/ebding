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
import java.time.Instant;
@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "request_for_quotation_item")
@SQLDelete(sql = "UPDATE {h-schema}request_for_quotation_item  SET status = 0 WHERE id=? AND version = ?")
@SQLRestriction("status <> 0")
public class RequestForQuotationItem extends ExPersistableEntity<String> {
    @Id

        @GeneratedValue
    @UuidGenerator
    private String id;
    private String prNumber;
    private String rfqNumber;
    private String itemNumber;
    //    number item line of pr in rfq
    private BigDecimal prItemNumber;
    //   short text
    @Column(columnDefinition = "varchar(4000)")
    private String name;
    //   long text
    @Column(columnDefinition = "varchar(255)")
    private String remark;
    private BigDecimal perUnit;
    //    currency
    private String currencyCode;
    private BigDecimal netTotalAmount;
    private String oem;
    private String serialNumber;
    private BigDecimal taxAmount;
    @Column(columnDefinition = "varchar(5000)")
    private String specifications;
    private String partNo;
    private String manufacturer;
    private String equivalentManufacturer;
    private BigDecimal valuationPrice;
    private String purpose;
    private String divisionRefNo;
    private String partCode; //phần
    private String prItemId;
    private BigDecimal pricePerUnit;
    private BigDecimal pricePerUnitNew;
    private String state; // trạng thái, mặc định các trạng thái nul

    //rfq New
    private String biddingPackageId;
    private String biddingPackageCode;
    private String materialCode;
    private String materialName;
    @Column(columnDefinition = "varchar(255)")
    private String unit;
    @Column(columnDefinition = "varchar(4000)")
    private BigDecimal quantity;
    private BigDecimal netPrice;
    private String taxPercent;
    private BigDecimal totalAmount;
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant plannedDeliveryTime;
    private String description;
    private String note;
    private String vendorSelectionPlanId; // id kế hoạch lựa chọn nhà thầu

    @Override
    public String getAuditParentRefKey() {
        return this.getRfqNumber();
    }
}