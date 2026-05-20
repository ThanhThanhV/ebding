package com.xdp.model;

import com.xdp.event.AuditTrailListener;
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
@Table(name = "estimate_appraisal")
@SQLDelete(sql = "UPDATE {h-schema}estimate_appraisal SET status = 0 WHERE id=? AND version = ?")
@SQLRestriction("status <> 0")
public class EstimateAppraisal extends ExPersistableEntity<String> {
    @Id

        @GeneratedValue
    @UuidGenerator
    private String id;
    private String prNumber;
    //    so don hang
    @Column(columnDefinition = "varchar(255)")
    private String divisionRefNo;
    private String prName;
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant requestDate;
    //    bao cao du toan
    private String costEstimateRefNo;
    //    ngay ban hanh
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant approvedDate;
    private String state;
    @Column(columnDefinition = "varchar(1000)")
    private String remark;
    //    don vi lap du toan
    @Column(columnDefinition = "varchar(255)")
    private String estimateReleaseUnit;
    @Column(columnDefinition = "varchar(255)")
    private String estimateReleaseCode;
    //    Quy trình lập và thẩm định dự toán
    @Column(columnDefinition = "varchar(100)")
    private String budgetingAndAppraisalProcess;
    private String estimator;
    //    Ngày hiệu lực *
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant validFrom;
    //    Về cơ sở pháp lý *
    private String legalBasisAppreciate;
    @Column(columnDefinition = "varchar(1000)")
    private String comment;
    //    Về thời gian lập dự toán *
    private String estimateReleaseAppreciate;
    //    Nội dung chưa phù hợp
    @Column(columnDefinition = "varchar(1000)")
    private String inappropriateContent;
    //    Về nội dung dự toán và cơ sở lập dự toán *
    private String estimateContentAppreciate;
    //    Nội dung chưa đáp ứng
    @Column(columnDefinition = "varchar(1000)")
    private String unresponsiveContent;
    //    Phương pháp xác định dự toán *
    @Column(columnDefinition = "varchar(1000)")
    private String estimateDeterminingMethod;
    //    Giá trị nguồn vốn được phê duyệt *
    @Column(columnDefinition = "varchar(1000)")
    private String approvedCapitalValue;
    //    Giá trị dự toán sau khi thẩm định *
    @Column(columnDefinition = "varchar(1000)")
    private String estimatedValueAfterAppraisal;
    //    Tăng giảm các khoản mục chi phí so với giá trị nguồn vốn được phê duyệt *
    @Column(columnDefinition = "varchar(1000)")
    private String differentialFee;
    @Column(columnDefinition = "varchar(1000)")
    private String evaluationResult;
    private BigDecimal totalBaseAmount;
    //    so quyet dinh
    @Column(columnDefinition = "varchar(500)")
    private String decisionNo;
    //    cap tham quyen phe duyet
    private String authorLevel;
    //    ngay ban hanh
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant decisionPublishDate;
    private String reportNumber; // số báo cáo/biên bản
}
