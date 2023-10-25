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
public class EvaluationVersionDto {
    private String id;
    private String reOffer;
    private Integer task;
    private Date evaluationDate;
    private String result;
}
