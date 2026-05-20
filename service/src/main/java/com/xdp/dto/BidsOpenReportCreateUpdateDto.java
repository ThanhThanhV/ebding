package com.xdp.dto;

import com.xdp.command.BidsOpenReportCreateUpdateCommand;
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
public class BidsOpenReportCreateUpdateDto {
    private Long bidsOpenReportId;
    private String actorId;
    private String action;
    private List<BidsOpenReportCreateUpdateCommand.BidsVendorCreateCommand> bidsVendorCreateCommands;
    private List<BidsOpenReportCreateUpdateCommand.BidsBaseInfoCreateUpdateCommand> bidsBaseInfoCreateUpdateCommands;
}
