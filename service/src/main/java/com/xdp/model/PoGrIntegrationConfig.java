package com.xdp.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.annotations.UuidGenerator;

/**
 * Cấu hình mô hình xử lý E-Bidding (mỗi công ty 1 bản ghi).
 * integratePoGr: 1 - E-Bidding tích hợp PO-GR ERP, 0 - E-Bidding độc lập.
 */
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "po_gr_integration_config")
@SQLDelete(sql = "UPDATE {h-schema}po_gr_integration_config SET status = 0 WHERE id=? AND version = ?")
@SQLRestriction("status <> 0")
public class PoGrIntegrationConfig extends ExPersistableEntity<String> {
    @Id
    @GeneratedValue
    @UuidGenerator
    private String id;

    @Column(name = "integrate_po_gr", nullable = false)
    private Integer integratePoGr;

    @Column(length = 500)
    private String note;
}
