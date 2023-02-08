package com.xdp.model;

import com.xdp.lib.models.PersistableEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;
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
    private String divisionRefNo;
    private String prName;
    private Date requestDate;
//    bao cao du toan
    private String costEstimateRefNo;
//    ngay ban hanh
    private Date approvedDate;
    private String state;
//    don vi lap du toan
    private String estimateReleaseUnit;
    private String budgetingAndAppraisalProcess;
    private String estimator;
    private Date validTo;
    private String legalBasisAppreciate;
    private String remark;
    private String estimateReleaseAppreciate;
    private String inappropriateContent;
    private String estimateContentAppreciate;
    private String unresponsiveContent;
    private String estimateDeterminingMethod;
    private String approvedCapitalValue;
    private String estimatedValueAfterAppraisal;
    private String differentialFee;
    private String evaluationResult;
//    lay thong tin cua cac thanh vien to tham dinh du toan theo id cua to
    private String estimateAppraisalTeamId;
}
