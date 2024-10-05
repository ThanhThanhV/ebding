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
@Table(name = "bp_approval_vendor_report")
@SQLDelete(sql = "UPDATE {h-schema}bp_approval_vendor_report SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class BpApprovalVendorReport extends ExPersistableEntity<Long> {
    @Id
    @GenericGenerator(name = "id",strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
    private Long id;
    private String partCode;
    @Column(columnDefinition = "varchar(255)")
    private String remark;
    @Column(columnDefinition = "varchar(255)")
    private String summary;
    @Column(columnDefinition = "varchar(255)")
    private String extensionTerms;
    @Column(columnDefinition = "varchar(255)")
    private String paymentTerms;
    private Long biddingPackageApprovalId;
    private String negotiationPass;
}
