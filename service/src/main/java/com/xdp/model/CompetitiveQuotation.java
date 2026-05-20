package com.xdp.model;

import com.xdp.lib.annotation.IdSnowflake;
import com.xdp.workflow.sdk.model.WorkflowProcess;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.time.Instant;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "competitive_quotation")
@SQLDelete(sql = "UPDATE {h-schema}competitive_quotation SET status = 0 WHERE id=? AND version = ?")
@SQLRestriction("status <> 0")
public class CompetitiveQuotation extends ExPersistableEntity<Long> implements WorkflowProcess {

    @Id
    @IdSnowflake
    @GeneratedValue(generator = "id")
    private Long id;

    private String quotationCode;       // Mã báo giá
    private String title;               // Tên báo giá
    private String biddingPackageCode;  // Gói mua sắm (Chào hàng cạnh tranh)
    private String vendorCode;          // NCC (chọn từ danh sách YCCHG cạnh tranh)
    private Integer quoteVersion;       // Phiên bản (auto-increment)
    private String paymentTermCode;     // Điều khoản thanh toán
    private String paymentMethodCode;   // Hình thức thanh toán
    private String commercialTermCode;  // Điều khoản thương mại
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant effectiveDate;         // Ngày hiệu lực báo giá
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant expiredDate;           // Ngày hết hiệu lực báo giá
    private String state;               // Trạng thái workflow
    private Long processInstanceId;     // Workflow process ID
}
