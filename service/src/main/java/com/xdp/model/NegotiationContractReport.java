package com.xdp.model;

import com.xdp.event.AuditTrailListener;
import com.xdp.event.ChangeBidStateListener;
import com.xdp.lib.annotation.IdSnowflake;
import com.xdp.lib.models.PersistableEntity;
import com.xdp.workflow.sdk.model.WorkflowProcess;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import jakarta.persistence.*;
import java.time.Instant;
@EntityListeners({AuditTrailListener.class, ChangeBidStateListener.class})
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "negotiation_contract_report")
@SQLDelete(sql = "UPDATE {h-schema}negotiation_contract_report  SET status = 0 WHERE uuid=? AND version = ?")
@SQLRestriction("status <> 0")
public class NegotiationContractReport extends ExPersistableEntity<Long> implements WorkflowProcess {
    @Id
    @IdSnowflake
    @GeneratedValue(generator = "id")
    private Long id;

    private String type; // loại công văn đàm phán, biên bản đàm phán hợp đồng, báo cáo kết quả đàm phán 1 2
    private String biddingCode;
    @Column(columnDefinition = "varchar(500)")
    private String biddingName;
    @Column(columnDefinition = "varchar(500)")
    private String vendorSelectionMethod;//phương thức lựa chọn nhà thầu
    @Column(columnDefinition = "varchar(500)")
    private String vendorSelectionType;//hình thức lựa chọn nhà thầu
    @Column(columnDefinition = "varchar(255)")
    private String budgetAdjust;
    @Column(columnDefinition = "varchar(255)")
    private String budgetAdjustComment;
    @Column(columnDefinition = "varchar(255)")
    private String budgetAdjustContent;
    @Column(columnDefinition = "varchar(255)")
    private String budgetAdjustDecision;
    @Column(columnDefinition = "varchar(255)")
    private String clarifyContent;
    @Column(columnDefinition = "varchar(255)")
    private String clarifyDetail;
    @Column(columnDefinition = "varchar(255)")
    private String contact;
    @Column(columnDefinition = "varchar(255)")
    private String estimateBudgetAdjustUnit;
    @Column(columnDefinition = "varchar(255)")
    private String estimateBudgetAdjustValue;
    private String negoRequest;
    private String negotiationDecision;
    private String partCode;
    private String relateContent;
    private String reportContent;
    private String requestComment;
    private String requestContent;
    private String selectionPlanId;
    private String situationReport;
    private String tenderNoticeContent;
    @Column(columnDefinition = "varchar(255)")
    private String priceBidding;//giá gói thầu
    @Column(columnDefinition = "varchar(500)")
    private String typeContract;// loại hợp đồng
    @Column(columnDefinition = "varchar(255)")
    private String timeExecute;// thời gian thực hiện hợp đồng
    @Column(columnDefinition = "text")
    private String expertTeam; // tổ chuyên gia --> lưu json
    @Column(columnDefinition = "text")
    private String decision; // cơ sở pháp lý --> lưu json
    private String biddingState;
    @Column(columnDefinition = "text")
    private String teamSign; // thống nhất kí tên --> lưu json
    private String vendorCode; // thống nhất kí tên --> lưu json
    @Column(columnDefinition = "varchar(4000)")
    private String negotiationBuyer; //thành phần tham gia 2 --> lưu json
    @Column(columnDefinition = "varchar(500)")
    private String negotiationVendorName;
    @Column(columnDefinition = "varchar(500)")
    private String negotiationVendor; // thành phần đàm phán 1 2 3 --> lưu json
    @Column(columnDefinition = "text")
    private String part; // lưu json
//    luu uuid lien quan huy thau danh gia lai
    private String task;
    private String versionBidding;
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant negotiationDate;
    private String createBy;
    private String updateBy;

    @Column(length = 100)
    private String reportNumber;
    @Column(columnDefinition = "varchar(3000)")
    private String supplement;  // căn cứ bổ sung
// quy trình
    @Column(columnDefinition = "varchar(255)")
    private String state;
    @Column
    private Long processInstanceId;
}
