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

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;
@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "negotiation_contract_report_detail")
@SQLDelete(sql = "UPDATE {h-schema}negotiation_contract_report_detail SET status = 0 WHERE id= ? AND status <> ?")
@Where(clause="status <> 0")
public class NegotiationContractReportDetail extends ExPersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String biddingCode;
    @Column(columnDefinition = "nvarchar(500)")
    private String negotiationContractReportId;
    @Column(columnDefinition = "nvarchar(500)")
    private String partCode; //phần công việc 1 2
    private String accept;
    private String vendorCode;
    @Column(columnDefinition = "nvarchar(500)")
    private String relateContent; //nội dung liên quan 1
    @Column(columnDefinition = "nvarchar(500)")
    private String tenderNoticeContent; //nội dung thông báo nhà thầu 1
    @Column(columnDefinition = "nvarchar(MAX)")
    private String negotiationBuyer; //thành phần tham gia 2 --> lưu json
    @Column(columnDefinition = "nvarchar(500)")
    private String negotiationVendorName;
    ; // thành phần đàm phán 1 2 3 --> lưu json
    @Column(columnDefinition = "nvarchar(MAX)")
    private String negotiationVendor; // thành phần đàm phán 1 2 3 --> lưu json
    private Date negotiationDate; //1 2
    @Column(columnDefinition = "nvarchar(MAX)")
    private String contact; //1
    @Column(columnDefinition = "nvarchar(500)")
    private String selectionPlanId; // phạm vi công việc
    @Column(columnDefinition = "nvarchar(MAX)")
    private String reportContent; // nội dung biên bản
    private String totalPrice; // nội dung biên bản
    @Column(columnDefinition = "nvarchar(500)")
    private String negotiationDecision; // số công văn đàm phán --> lưu json
    @Column(columnDefinition = "nvarchar(500)")
    private String clarifyContent; // nội dung thương thảo làm rõ
    @Column(columnDefinition = "nvarchar(MAX)")
    private String clarifyContentDetail; // nội dung thương thảo làm rõ ( thông tin chi tiết) --> lưu json
    @Column(columnDefinition = "nvarchar(500)")
    private String situationReport; // Báo cáo tình huống
    @Column(columnDefinition = "nvarchar(500)")
    private String requestComment; // Ý kiến trong kiến nghị
    @Column(columnDefinition = "nvarchar(MAX)")
    private String requestContent; // Nội dung Kiến nghị
    @Column(columnDefinition = "nvarchar(500)")
    private String negoRequest; // Kiến nghị --> lưu json
    @Column(columnDefinition = "nvarchar(500)")
    private Boolean checkBudgetAdjust;
    private String budgetAdjustVendor; // điều chỉnh dự toán --> lưu json
    @Column(columnDefinition = "nvarchar(500)")
    private String budgetAdjustComment; // ý kiến điều chỉnh dự toán
    @Column(columnDefinition = "nvarchar(500)")
    private String budgetAdjustContent; // nội dung điều chỉnh dự toán
    @Column(columnDefinition = "nvarchar(500)")
    private String budgetAdjustDecision; // số quyết định dự toán --> lưu json
    @Column(columnDefinition = "nvarchar(500)")
    private String estimateBudgetAdjustValue; // dự toán điều chỉnh
    @Column(columnDefinition = "nvarchar(500)")
    private String estimateBudgetAdjustUnit; // dự toán điều chỉnh
    @Column(columnDefinition = "nvarchar(500)")
    private String executedContract; // thời gian thực hiện hợp đồng
    @Column(columnDefinition = "nvarchar(500)")
    private String warrantyPeriod; //thời gian bảo hành
    //    @Column(columnDefinition = "nvarchar(500)")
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
        return this.getNegotiationContractReportId();
    }
}
