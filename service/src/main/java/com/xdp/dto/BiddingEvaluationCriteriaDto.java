package com.xdp.dto;

import com.xdp.utils.enums.EvaluationCriteriaType;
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
public class BiddingEvaluationCriteriaDto {
    private Long id;
    private Long companyId;
    private Instant createDate;
    private String createBy;
    private Instant modifiedDate;
    private String updateBy;
    private Integer status;
    //khoá ngoại của bảng BiddingEvaluation
    private Long biddingEvaluationId;
    private String evaluationCriteriaId;
    private Boolean isSatisfied;
    private String vendorNote;
    private Double score;
    private Boolean isPassed;
    private String note;
    private String refTypeId;
    private EvaluationCriteriaType evaluationCriteriaType;
}
