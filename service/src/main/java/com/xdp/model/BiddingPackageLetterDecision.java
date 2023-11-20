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
import java.util.Date;
@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "bidding_package_letter_decision")
@SQLDelete(sql = "UPDATE {h-schema}bidding_package_letter_decision SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class BiddingPackageLetterDecision extends ExPersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String biddingPackageCode;
    private String biddingPackageLetterId;
    @Column(columnDefinition = "nvarchar(255)")
    private String decisionRefNo;
    private String decisionId;
    private Date approvedDate;
    @Column(columnDefinition = "nvarchar(255)")
    private String authorizationLevel;
    @Column(columnDefinition = "nvarchar(255)")
    private String type;
    @Column(columnDefinition = "nvarchar(255)")
    private String teamType;
    @Column(columnDefinition = "nvarchar(1000)")
    private String description;

}
