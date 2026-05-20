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
@Table(name = "document_appraisal_report")
@SQLDelete(sql = "UPDATE {h-schema}document_appraisal_report SET status = 0 WHERE id=? AND version = ?")
@SQLRestriction("status <> 0")
public class DocumentAppraisalReport extends ExPersistableEntity<Long> implements WorkflowProcess {
    @Id
    @IdSnowflake
    @GeneratedValue(generator = "id")
    private Long id;

    @Column(columnDefinition = "varchar(255)")
    private String type; // BiddingReportTypeEnum

    private String state; // BiddingReportStateEnum

    @Column(columnDefinition = "varchar(255)")
    private String biddingPackageCode;

    @Column(columnDefinition = "varchar(500)")
    private String biddingPackageName;

    private String vendorSelectionMethod; // phương thức lựa chọn: 1 túi, 2 túi

    //   Kiến nghị của bên mời thầu về kết quả đánh giá hồ sơ đề xuất về kỹ thuật *
    @Column(columnDefinition = "varchar(4000)")
    private String bidSolicitorPropose;

    //    Kiến nghị của Tổ thẩm định về kết quả lựa chọn nhà thầu *
    @Column(columnDefinition = "varchar(4000)")
    private String appraisalTeamPropose;

    private String biddingType;

    private String contractType;

    @Column(columnDefinition = "varchar(4000)")
    private String generalDecisionLegalInfo;

    //    danh sach quyet dinh, cong van cua thong tin co ban
    @Column(columnDefinition = "varchar(4000)")
    private String baseInfoLegalInfo;

    //    can cu bo sung cua quyet dinh chung
    @Column(columnDefinition = "varchar(1000)")
    private String decisionAddGrounds;

    //    can cu bo sung cua thong tin co ban
    @Column(columnDefinition = "varchar(1000)")
    private String baseInfoAddGrounds;

    //    Tóm tắt toàn bộ quá trình tổ chức lựa chọn nhà thầu
    //    Báo cáo đánh giá HSĐXKT
    @Column(columnDefinition = "varchar(1000)")
    private String techProEvaluationReport;

    //    bao cao  danh gia HSDXTC
    @Column(columnDefinition = "varchar(1000)")
    private String financeProposalReport;

    //    Tóm tắt toàn bộ quá trình tổ chức lựa chọn nhà thầu *
    @Column(columnDefinition = "varchar(1000)")
    private String vendorSelectionSummary;

    //    ý kiến của tổ thẩm định
    @Column(columnDefinition = "varchar(1000)")
    private String appraisalTeamComment;

    //    ve y kien khac biet bao luu
//    Tổng hợp các ý kiến khác biệt, bảo lưu của các thành viên tổ chuyên gia (nếu có)
    @Column(columnDefinition = "varchar(255)")
    private String expertDiffOpinionComment;

    //    Ý kiến thẩm định về các ý kiến khác biệt, bảo lưu của các thành viên tổ chuyên gia (nếu có)
    @Column(columnDefinition = "varchar(255)")
    private String expertDiffAppraisalComment;

    //    Tổng hợp các ý kiến khác biệt, bảo lưu của bên mời thầu với tổ chuyên gia (nếu có)ư
    @Column(columnDefinition = "varchar(255)")
    private String bidDiffOpinionComment;

    //    Ý kiến thẩm định về ý kiến khác biệt, bảo lưu của bên mời thầu với tổ chuyên gia (nếu có)
    @Column(columnDefinition = "varchar(255)")
    private String bidDiffAppraisalComment;

    //    nhận xét
    @Column(columnDefinition = "varchar(4000)")
    private String comment;

    @Column(columnDefinition = "varchar(4000)")
    private String propose;

    @Column(columnDefinition = "varchar(1000)")
    private String appraisalTeamNo;

    //    thong tin nha thau kien nghi trung thau
//    có chứa Kiến nghị của Tổ chuyên gia về kết quả lựa chọn nhà thầu *
    @Column(columnDefinition = "text")
    private String proposeContractor;

    private String task;

    //Số báo cáo
    private String reportNumber;

    //Ngày tạo báo cáo
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant reportDate;
    private String note;

    private Long processInstanceId;
    private String darState;

    private String createBy;
    private String updateBy;
}
