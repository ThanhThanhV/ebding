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
@Table(name = "bidding_package_letter_decision")
public class BiddingPackageLetterDecision extends PersistableEntity<String> {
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
    @Column(columnDefinition = "nvarchar(2001)")
    private String noteBaseAndAdditional;

}
