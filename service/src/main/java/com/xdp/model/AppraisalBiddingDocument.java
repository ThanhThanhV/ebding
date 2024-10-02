package com.xdp.model;

import com.xdp.event.AuditTrailListener;
import com.xdp.lib.models.PersistableEntity;
import com.xdp.workflow.sdk.model.WorkflowProcess;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import jakarta.persistence.*;
@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "appraisal_bidding_document")
@SQLDelete(sql = "UPDATE {h-schema}appraisal_bidding_document SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class AppraisalBiddingDocument extends ExPersistableEntity<Long> implements WorkflowProcess {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String uuid;

    private Long id;
    @Column(columnDefinition = "varchar(255)")
    private String biddingCode;
    @Column(columnDefinition = "varchar(255)")
    private String biddingName;
    private String biddingDocumentId;
    private String biddingDocumentCode;
    private String decisionId;
    @Column(columnDefinition = "varchar(1000)")
    private String legalGround; // căn cứ pháp lí
    @Column(columnDefinition = "varchar(1000)")
    private String legalGroundOpinion; // ý kiến căn cứ pháp lí
    @Column(columnDefinition = "varchar(1000)")
    private String biddingDocumentContent; // nội dung HSMT
    @Column(columnDefinition = "varchar(1000)")
    private String biddingDocumentContentOpinion; // ý kiến nội dung HSMT
    @Column(columnDefinition = "varchar(1000)")
    private String opinionOther; // các ý kiến khác biệt
    @Column(columnDefinition = "varchar(1000)")
    private String opinionOtherContent; // nội dung các ý kiến khác biệt
    @Column(columnDefinition = "varchar(1000)")
    private String biddingDocumentContentComment; // nhận xét về nội dung HSMT
    private String accept;
    @Column(columnDefinition = "varchar(1000)")
    private String employee;
    private String state;

    private Long processInstanceId;
    private String ppState;

}
