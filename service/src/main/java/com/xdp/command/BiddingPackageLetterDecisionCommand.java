package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import jakarta.persistence.Column;
import java.io.Serializable;
import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class BiddingPackageLetterDecisionCommand implements Serializable {
    private String biddingPackageCode;
    private String biddingPackageLetterId;
    @Column(columnDefinition = "varchar(255)")
    private String decisionRefNo;
    private String decisionId;
    private Date approvedDate;
    private String authorizationLevel;
    private String type;
    private String teamType;
    private String description;
}