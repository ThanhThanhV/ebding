package com.xdp.dto;

import com.xdp.command.BoRequestReportCreateUpdateCommand;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class BoRequestReportCreateUpdateDto {
    private String bidOpenRequestReportId;
    private String actorId;
    private String action;
    private List<BoRequestReportCreateUpdateCommand.BoRequestReportDecisionCommand> decisionCommands;
    private List<BoRequestReportCreateUpdateCommand.BoRequestReportVendorCommand> vendorCommands;
}
