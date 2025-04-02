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
    private Boolean hasCriteriaDiameter;
    private Boolean hasCriteriaSpread;
    private Boolean hasCriteriaHeight;
    private Boolean hasCriteriaOther;
    private Date criteriaDeliveryTime;
    private Boolean hasCriteriaPaymentMethod;
    private Double advanceRate;
    private Double paymentTime;
    private Boolean isPassDiameter;
    private Boolean isPassSpread;
    private Boolean isPassHeight;
    private Boolean isPassOther;
    private Boolean isPassDeliveryTime;
    private Boolean isPassPaymentMethod;
    private String type;
}
