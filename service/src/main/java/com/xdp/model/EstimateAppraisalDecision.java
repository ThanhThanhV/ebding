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
@Table(name = "estimate_appraisal_decision")
public class EstimateAppraisalDecision  extends PersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    @Column(columnDefinition = "nvarchar(255)")
    private String number;
    private Date effectDate;
    private Date releaseDate;
    @Column(columnDefinition = "nvarchar(255)")
    private String description;
    private String releaseOffice;
    private String estimateAppraisalId;
    private String decisionId;
}
