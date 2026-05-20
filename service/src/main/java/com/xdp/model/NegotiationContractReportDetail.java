package com.xdp.model;

import com.xdp.event.AuditTrailListener;
import com.xdp.lib.annotation.IdSnowflake;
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
@Table(name = "negotiation_contract_report_detail")
@SQLDelete(sql = "UPDATE {h-schema}negotiation_contract_report_detail SET status = 0 WHERE id= ? AND status <> ?")
@SQLRestriction("status <> 0")
public class NegotiationContractReportDetail extends ExPersistableEntity<Long> {
    @Id
    @IdSnowflake
    @GeneratedValue(generator = "id")
    private Long id;
    private String biddingCode;
    private Long negotiationContractReportId;
    @Column(columnDefinition = "varchar(500)")
    private String partCode; //phần công việc 1 2
    private String accept;
    private String vendorCode;
    @Column(columnDefinition = "varchar(500)")
    private String relateContent; //nội dung liên quan 1
    @Column(columnDefinition = "varchar(500)")
    private String tenderNoticeContent; //nội dung thông báo nhà thầu 1
    @Column(columnDefinition = "text")
    private String negotiationBuyer; //thành phần tham gia 2 --> lưu json
    @Column(columnDefinition = "varchar(500)")
    private String negotiationVendorName;
    ; // thành phần đàm phán 1 2 3 --> lưu json
    @Column(columnDefinition = "varchar(4000)")
    private String negotiationVendor; // thành phần đàm phán 1 2 3 --> lưu json
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant negotiationDate; //1 2
    @Column(columnDefinition = "text")
    private String contact; //1
    @Column(columnDefinition = "varchar(500)")
    private String selectionPlanId; // phạm vi công việc
    @Column(columnDefinition = "text")
    private String reportContent; // nội dung biên bản
    @Column(columnDefinition = "varchar(4000)")
    private String totalPrice; // nội dung biên bản
    @Column(columnDefinition = "varchar(500)")
    private String negotiationDecision; // số công văn đàm phán --> lưu json
    @Column(columnDefinition = "varchar(500)")
    private String clarifyContent; // nội dung thương thảo làm rõ
    @Column(columnDefinition = "text")
    private String clarifyContentDetail; // nội dung thương thảo làm rõ ( thông tin chi tiết) --> lưu json
    @Column(columnDefinition = "varchar(500)")
    private String situationReport; // Báo cáo tình huống
    @Column(columnDefinition = "varchar(500)")
    private String requestComment; // Ý kiến trong kiến nghị
    @Column(columnDefinition = "text")
    private String requestContent; // Nội dung Kiến nghị
    @Column(columnDefinition = "varchar(500)")
    private String negoRequest; // Kiến nghị --> lưu json
    @Column(columnDefinition = "varchar(500)")
    private String checkBudgetAdjust;
    private String budgetAdjustVendor; // điều chỉnh dự toán --> lưu json
    @Column(columnDefinition = "varchar(500)")
    private String budgetAdjustComment; // ý kiến điều chỉnh dự toán
    @Column(columnDefinition = "varchar(500)")
    private String budgetAdjustContent; // nội dung điều chỉnh dự toán
    @Column(columnDefinition = "varchar(500)")
    private String budgetAdjustDecision; // số quyết định dự toán --> lưu json
    @Column(columnDefinition = "varchar(500)")
    private String estimateBudgetAdjustValue; // dự toán điều chỉnh
    @Column(columnDefinition = "varchar(500)")
    private String estimateBudgetAdjustUnit; // dự toán điều chỉnh
    @Column(columnDefinition = "varchar(500)")
    private String executedContract; // thời gian thực hiện hợp đồng
    @Column(columnDefinition = "varchar(500)")
    private String warrantyPeriod; //thời gian bảo hành
    //    @Column(columnDefinition = "varchar(500)")
//    private String teamSign; // thống nhất kí tên --> lưu json
    private String evaluationId; // id đánh giá tài chính
    private String mailStatus; // trạng thái gửi mail
    private String handleSituation; // xử lí tình huôngs
    private Boolean success; // xử lí tình huôngs
    private Boolean isUse;
    private BigDecimal totalSale;
    private String allVendorQuote;
    private String prDecision;
    private String content;
    private String reportNumber;

    @Override
    public String getAuditParentRefKey() {
        return this.getNegotiationContractReportId()+"";
    }
}
