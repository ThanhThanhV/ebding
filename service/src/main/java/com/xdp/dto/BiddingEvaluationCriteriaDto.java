package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class BiddingEvaluationCriteriaDto {
    private Long id;
    private Long companyId;
    private Date createDate;
    private String createBy;
    private Date modifiedDate;
    private String updateBy;
    private Integer status;
    //khoá ngoại của bảng BiddingEvaluation
    private Long biddingEvaluationId;
    private String content;
    private String description;
    private String detail;
    private Boolean isSatisfied;
    private Boolean isPassed;
    private String type;
}
