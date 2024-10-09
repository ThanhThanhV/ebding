package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class BiddingReportEvaluationResultCommand implements Serializable {
    @NotNull
    private String configEvaluationCode;
    @NotNull
    private String partCode;
    @NotNull
    private String content; // nội dung đánh giá
}
