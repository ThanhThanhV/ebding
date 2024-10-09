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

import jakarta.persistence.*;
import java.util.Date;
@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "estimate_appraisal_decision")
@SQLDelete(sql = "UPDATE {h-schema}estimate_appraisal_decision SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class EstimateAppraisalDecision  extends ExPersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    @Column(columnDefinition = "varchar(255)")
    private String number;
    private Date effectDate;
    private Date releaseDate;
    @Column(columnDefinition = "varchar(255)")
    private String description;
    private String releaseOffice;
    private String estimateAppraisalId;
    private String decisionId;
}
