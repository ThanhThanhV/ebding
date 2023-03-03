package com.xdp.dto;

import com.xdp.command.BidsOpenReportCreateUpdateCommand;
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
public class BidsOpenReportCreateUpdateDto {
    private String bidsOpenReportId;
    private String actorId;
    private String action;
    private List<BidsOpenReportCreateUpdateCommand.BidsVendorCreateCommand> bidsVendorCreateCommands;
    private List<BidsOpenReportCreateUpdateCommand.BidsBaseInfoCreateUpdateCommand> bidsBaseInfoCreateUpdateCommands;
}
