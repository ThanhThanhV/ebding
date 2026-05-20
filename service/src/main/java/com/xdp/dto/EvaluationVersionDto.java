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
public class EvaluationVersionDto {
    private String id;
    private String reOffer;
    private Integer task;
    private Instant evaluationDate;
    private String result;
}
