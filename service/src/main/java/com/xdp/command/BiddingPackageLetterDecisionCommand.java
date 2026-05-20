package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import jakarta.persistence.Column;
import java.io.Serializable;
import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class BiddingPackageLetterDecisionCommand implements Serializable {
    private String biddingPackageCode;
    private String biddingPackageLetterId;
    @Column(columnDefinition = "varchar(255)")
    private String decisionRefNo;
    private String decisionId;
    private Instant approvedDate;
    private String authorizationLevel;
    private String type;
    private String teamType;
    private String description;
}