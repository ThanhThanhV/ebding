package com.xdp.model;

import com.xdp.lib.models.PersistableEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;
import java.util.Date;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "estimate_appraisal")
public class EstimateAppraisal extends PersistableEntity<String> {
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
    //    don vi lap du toan
    @Column(columnDefinition = "nvarchar(255)")
    private String estimateReleaseUnit;
    @Column(columnDefinition = "nvarchar(100)")
    private String budgetingAndAppraisalProcess;
    private String estimator;
    private Date validFrom;
    private String legalBasisAppreciate;
    @Column(columnDefinition = "nvarchar(1000)")
    private String comment;
    private String estimateReleaseAppreciate;
    @Column(columnDefinition = "nvarchar(1000)")
    private String inappropriateContent;
    private String estimateContentAppreciate;
    @Column(columnDefinition = "nvarchar(1000)")
    private String unresponsiveContent;
    @Column(columnDefinition = "nvarchar(1000)")
    private String estimateDeterminingMethod;
    @Column(columnDefinition = "nvarchar(1000)")
    private String approvedCapitalValue;
    @Column(columnDefinition = "nvarchar(1000)")
    private String estimatedValueAfterAppraisal;
    @Column(columnDefinition = "nvarchar(1000)")
    private String differentialFee;
    @Column(columnDefinition = "nvarchar(1000)")
    private String evaluationResult;
    //    lay thong tin cua cac thanh vien to tham dinh du toan theo id cua to
    private String estimateAppraisalTeamId;
}
