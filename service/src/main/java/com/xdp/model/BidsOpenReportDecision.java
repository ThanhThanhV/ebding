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
@Table(name = "bids_open_report_decisions")
public class BidsOpenReportDecision extends PersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String biddingPackageCode;
    private String bidsOpenReportId;
    @Column(columnDefinition = "nvarchar(255)")
    private String decisionRefNo;
    private String decisionId;
    private Date approvedDate;
    private String authorizationLevel;
    private String type;
    private String description;

}
