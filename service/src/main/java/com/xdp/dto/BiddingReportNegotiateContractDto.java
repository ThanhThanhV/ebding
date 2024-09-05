package com.xdp.dto;

import com.xdp.command.DecisionCommand;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import jakarta.validation.constraints.NotNull;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class BiddingReportNegotiateContractDto {
    private String partCode;
    private DecisionCommand decision;
    private String propose;
    private String negotiateContext;
}
