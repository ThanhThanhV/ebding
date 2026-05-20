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
@Table(name = "bidding_package_letter_decision")
@SQLDelete(sql = "UPDATE {h-schema}bidding_package_letter_decision SET status = 0 WHERE id=? AND version = ?")
@SQLRestriction("status <> 0")
public class BiddingPackageLetterDecision extends ExPersistableEntity<String> {
    @Id

        @GeneratedValue
    @UuidGenerator
    private String id;
    private String biddingPackageCode;
    private Long biddingPackageLetterId;
    @Column(columnDefinition = "varchar(255)")
    private String decisionRefNo;
    private String decisionId;
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant approvedDate;
    @Column(columnDefinition = "varchar(255)")
    private String authorizationLevel;
    @Column(columnDefinition = "varchar(255)")
    private String type;
    @Column(columnDefinition = "varchar(255)")
    private String teamType;
    @Column(columnDefinition = "varchar(1000)")
    private String description;

}
