package com.xdp.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.xdp.lib.dto.PageResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class EvaluationTypeDto {
    private String id;
    private String evaluationFormId;
    private boolean isForBidding;
    @JsonProperty("change")
    private Boolean isChange;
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
    private BigDecimal totalBaseAmount;
    //    doanh thu binh quan hang nam
    private BigDecimal averageAnnualRevenue;
    //    gia tri hop dong tuong tu
    private BigDecimal sameContractAmount;
    //    nguon luc tai chinh
    private BigDecimal financialResourceAmount;
    private Integer number;
    private Integer belong;
    private PageResponse<EvaluationCriteriaDto> criteria;
    private String createBy;
    private Instant createDate;
    private String updateBy;
    private Instant modifiedDate;
    private Long version;
    private String minimumScore;
    private String maximumScore;
    private Boolean splitPart;
}
