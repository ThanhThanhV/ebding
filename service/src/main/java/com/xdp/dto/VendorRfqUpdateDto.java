package com.xdp.dto;

import com.xdp.command.VendorRfqUpdateCommand;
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
public class VendorRfqUpdateDto {
    private String actor;
    private String rfqNumber;
    private String prNumber;
    private List<VendorRfqUpdateCommand.VendorRfqItemUpdateCommand> itemUpdateCommandList;
}
