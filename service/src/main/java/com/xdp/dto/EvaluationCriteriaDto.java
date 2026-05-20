package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class EvaluationCriteriaDto {
    private String id;
    private String evaluationTypeId;
    private String description;
    private String request;
    private String evaluationContent;
    private String evaluationRequest;
    private Integer score;
    private String note;
    private String criteria;
    private String role;
    private String totalExperience;
    private String sameExperience;
    private String qualification;
    private String target;
    private Integer totalScore;
    private String document;
    private String independentContractor;
    private String allConsortiumMembers;
    private String eachConsortiumMember;
    private String leastConsortiumMember;
    private String specialSubcontractors;
    private String evaluationCriteriaId;
    private String evaluationSpecDetailId;
    private Integer quantity;
    private String shortenCode;
    private String requirementContent;
    private String biddingForm;
    private String certificate;
    private Integer number;
    private String text;
    private Integer belong;
    private Integer status;
    private String createBy;
    private Instant createDate;
    private String updateBy;
    private Instant modifiedDate;
    private Long version;
    private String parentNumber;
    private String indexNumber;
    private Integer minimumScore;
    private Integer maximumScore;
    private String partCode;
    private String evaluationId;
}
