package com.xdp.dto;

import com.xdp.model.EvaluationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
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
    private Date createDate;
    private String updateBy;
    private Date modifiedDate;
    private Long version;
}
