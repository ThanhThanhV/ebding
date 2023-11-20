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
@Table(name = "estimate_appraisal")
@SQLDelete(sql = "UPDATE {h-schema}estimate_appraisal SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class EstimateAppraisal extends ExPersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String prNumber;
    //    so don hang
    @Column(columnDefinition = "nvarchar(255)")
    private String divisionRefNo;
    private String prName;
    private Date requestDate;
    //    bao cao du toan
    private String costEstimateRefNo;
    //    ngay ban hanh
    private Date approvedDate;
    private String state;
    @Column(columnDefinition = "nvarchar(1000)")
    private String remark;
    //    don vi lap du toan
    @Column(columnDefinition = "nvarchar(255)")
    private String estimateReleaseUnit;
    @Column(columnDefinition = "nvarchar(255)")
    private String estimateReleaseCode;
    //    Quy trình lập và thẩm định dự toán
    @Column(columnDefinition = "nvarchar(100)")
    private String budgetingAndAppraisalProcess;
    private String estimator;
    //    Ngày hiệu lực *
    private Date validFrom;
    //    Về cơ sở pháp lý *
    private String legalBasisAppreciate;
    @Column(columnDefinition = "nvarchar(1000)")
    private String comment;
    //    Về thời gian lập dự toán *
    private String estimateReleaseAppreciate;
    //    Nội dung chưa phù hợp
    @Column(columnDefinition = "nvarchar(1000)")
    private String inappropriateContent;
    //    Về nội dung dự toán và cơ sở lập dự toán *
    private String estimateContentAppreciate;
    //    Nội dung chưa đáp ứng
    @Column(columnDefinition = "nvarchar(1000)")
    private String unresponsiveContent;
    //    Phương pháp xác định dự toán *
    @Column(columnDefinition = "nvarchar(1000)")
    private String estimateDeterminingMethod;
    //    Giá trị nguồn vốn được phê duyệt *
    @Column(columnDefinition = "nvarchar(1000)")
    private String approvedCapitalValue;
    //    Giá trị dự toán sau khi thẩm định *
    @Column(columnDefinition = "nvarchar(1000)")
    private String estimatedValueAfterAppraisal;
    //    Tăng giảm các khoản mục chi phí so với giá trị nguồn vốn được phê duyệt *
    @Column(columnDefinition = "nvarchar(1000)")
    private String differentialFee;
    @Column(columnDefinition = "nvarchar(1000)")
    private String evaluationResult;
    private BigDecimal totalBaseAmount;
    //    so quyet dinh
    @Column(columnDefinition = "nvarchar(500)")
    private String decisionNo;
    //    cap tham quyen phe duyet
    private String authorLevel;
    //    ngay ban hanh
    private Date decisionPublishDate;
    private String reportNumber; // số báo cáo/biên bản
}
