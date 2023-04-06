package com.xdp.dto;

import com.xdp.lib.dto.PageResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.PageImpl;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class EvaluationTypeDto {
    private String id;
    private String evaluationFormId;
    private boolean isForBidding;
    private String evaluationMethod;
    private String score;
    private String scoreTech;
    private Integer minScore;
    private Integer percentageScoreTech;
    private Integer percentageScorePrice;
    private Integer status;
    private String evaluationId;
    private Integer totalScore;
    private String evaluationName;
    private String evaluationCode;
    private PageResponse<EvaluationCriteriaDto> criteria;
    private String createBy;
    private Date createDate;
    private String updateBy;
    private Date modifiedDate;
    private Long version;
}
