package com.xdp.dto;

import com.xdp.model.EvaluationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class EvaluationFormDto {
    private String id;
    private String code;
    private String name;
    private String biddingCode;
    private String biddingName;
    private String biddingType;
    private String biddingMethod;
    private List<EvaluationType> evaluationTypes;
    private String state;
    private String biddingForm;
    private Integer status;
    private String createBy;
    private Instant createDate;
    private String updateBy;
    private Instant modifiedDate;
    private Long version;
}
