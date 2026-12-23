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

import java.time.Instant;

/**
 * Lịch sử thay đổi cấu hình tích hợp PO-GR (Audit Log).
 */
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "po_gr_integration_config_history")
@SQLDelete(sql = "UPDATE {h-schema}po_gr_integration_config_history SET status = 0 WHERE id=? AND version = ?")
@SQLRestriction("status <> 0")
public class PoGrIntegrationConfigHistory extends ExPersistableEntity<String> {
    @Id
    @GeneratedValue
    @UuidGenerator
    private String id;

    @Column(name = "config_id", nullable = false)
    private String configId;            // id bảng po_gr_integration_config

    @Column(name = "action_time", nullable = false)
    private Instant actionTime;         // Thời gian

    private String performerUid;        // Người thực hiện - user id
    private String performerName;       // Người thực hiện - họ tên
    private String performerEmail;      // Người thực hiện - email

    private Integer oldValue;           // Giá trị cũ (null nếu là lần cấu hình đầu tiên)
    private String oldValueLabel;
    @Column(nullable = false)
    private Integer newValue;           // Giá trị mới
    private String newValueLabel;

    @Column(name = "old_allow_direct_po")
    private Integer oldAllowDirectPo;   // Cho phép tạo PO trực tiếp - giá trị cũ (null ở lịch sử trước khi có cờ)
    @Column(name = "new_allow_direct_po")
    private Integer newAllowDirectPo;   // Cho phép tạo PO trực tiếp - giá trị mới

    @Column(length = 500)
    private String note;                // Ghi chú / Lý do thay đổi
}
