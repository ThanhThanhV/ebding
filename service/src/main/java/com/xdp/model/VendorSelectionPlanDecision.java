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
@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "vendor_selection_plan_decision")
@SQLDelete(sql = "UPDATE {h-schema}vendor_selection_plan_decision  SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class VendorSelectionPlanDecision extends ExPersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String number;
    private String effectDate;
    private String releaseDate;
    @Column(columnDefinition = "varchar(4000)")
    private String description;
    private String releaseOffice;
    private Long vendorSelectionPlanId;
    @Column(columnDefinition = "varchar(500)")
    private String decision;
    private String type;

    @Override
    public String getAuditParentRefKey() {
        return this.getVendorSelectionPlanId().toString();
    }
}
