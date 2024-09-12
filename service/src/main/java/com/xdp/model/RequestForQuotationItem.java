package com.xdp.model;

import com.xdp.event.AuditTrailListener;
import com.xdp.lib.models.PersistableEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.Date;
@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "request_for_quotation_item")
@SQLDelete(sql = "UPDATE {h-schema}request_for_quotation_item  SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class RequestForQuotationItem extends ExPersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String prNumber;
    private String rfqNumber;
    private String itemNumber;
    //    number item line of pr in rfq
    private BigDecimal prItemNumber;
    private String materialCode;
    //   short text
    @Column(columnDefinition = "varchar(4000)")
    private String name;
    //   long text
    @Column(columnDefinition = "varchar(4000)")
    private String description;
    @Column(columnDefinition = "varchar(255)")
    private String remark;
    private Date plannedDeliveryTime;
    private BigDecimal quantity;
    @Column(columnDefinition = "varchar(255)")
    private String unit;
    private BigDecimal netPrice;
    private BigDecimal perUnit;
    //    currency
    private String currencyCode;
    private BigDecimal netTotalAmount;
    private String serialNumber;
    private String oem;

    @Override
    public String getAuditParentRefKey() {
        return this.getRfqNumber();
    }
}