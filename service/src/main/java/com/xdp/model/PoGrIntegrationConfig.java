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

    /**
     * Giá trị mặc định khi đồng bộ PR (YCMS) sang PR của scm-po — PR ebidding không có hai trường này
     * mà scm-po bắt buộc. Chỉ dùng khi integratePoGr = 1.
     */
    /** Loại mua hàng scm-po (mã PurType) gán cho PR đồng bộ sang. */
    @Column(name = "default_scm_type", length = 50)
    private String defaultScmType;

    /** Hình thức mua scm-po: centralized / decentralized. */
    @Column(name = "default_scm_purchase_type", length = 30)
    private String defaultScmPurchaseType;

    /** Cho phép tạo PO trực tiếp: 1 - cho phép, 0 - không cho phép (null ở bản ghi cũ = không cho phép). Chỉ dùng khi integratePoGr = 1. */
    @Column(name = "allow_direct_po")
    private Integer allowDirectPo;
}
