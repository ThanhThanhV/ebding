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
@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "vendor_selection_plan_part")
@SQLDelete(sql = "UPDATE {h-schema}vendor_selection_plan_part  SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class VendorSelectionPlanPart extends ExPersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String partCode; // phần
    private Long vendorSelectionPlanId;
    private String biddingPackageCode;
    private BigDecimal generalNetPrice;
    private BigDecimal generalTaxAmount;
    private BigDecimal generalTotalAmount;
    private BigDecimal finalTotalAmount; // là giá sau cùng, bao gồm sau điều chỉnh dự toán, mặc định bằng giá generalTotalAmount

    @Override
    public String getAuditParentRefKey() {
        return this.getVendorSelectionPlanId().toString();
    }
}
