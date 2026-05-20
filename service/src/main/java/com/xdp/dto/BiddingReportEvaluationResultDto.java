package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class BiddingReportEvaluationResultDto {
    @NotNull
    private String configEvaluationCode;
    @NotNull
    private String partCode;
    @NotNull
    private String content; // nội dung đánh giá
}
