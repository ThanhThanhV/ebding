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
import java.time.Instant;
@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "estimate_appraisal_decision")
@SQLDelete(sql = "UPDATE {h-schema}estimate_appraisal_decision SET status = 0 WHERE id=? AND version = ?")
@SQLRestriction("status <> 0")
public class EstimateAppraisalDecision  extends ExPersistableEntity<String> {
    @Id

        @GeneratedValue
    @UuidGenerator
    private String id;
    @Column(columnDefinition = "varchar(255)")
    private String number;
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant effectDate;
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant releaseDate;
    @Column(columnDefinition = "varchar(255)")
    private String description;
    private String releaseOffice;
    private String estimateAppraisalId;
    private String decisionId;
}
