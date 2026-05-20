package com.xdp.dto;

import com.xdp.command.BoRequestReportCreateUpdateCommand;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class BoRequestReportCreateUpdateDto {
    private Long bidOpenRequestReportId;
    private String actorId;
    private String action;
    private List<BoRequestReportCreateUpdateCommand.BoRequestReportDecisionCommand> decisionCommands;
    private List<BoRequestReportCreateUpdateCommand.BoRequestReportVendorCommand> vendorCommands;
}
