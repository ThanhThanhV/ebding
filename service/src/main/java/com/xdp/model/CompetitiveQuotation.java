package com.xdp.model;

import com.xdp.workflow.sdk.model.WorkflowProcess;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import java.util.Date;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "competitive_quotation")
@SQLDelete(sql = "UPDATE {h-schema}competitive_quotation SET status = 0 WHERE id=? AND version = ?")
@Where(clause = "status <> 0")
public class CompetitiveQuotation extends ExPersistableEntity<Long> implements WorkflowProcess {

    @Id
    @GenericGenerator(name = "id", strategy = "com.xdp.lib.generator.SnowflakeId")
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
    private Date effectiveDate;         // Ngày hiệu lực báo giá
    private Date expiredDate;           // Ngày hết hiệu lực báo giá
    private String state;               // Trạng thái workflow
    private Long processInstanceId;     // Workflow process ID
}
