package com.xdp.dto;

import com.xdp.command.VendorRfqUpdateCommand;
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
public class VendorRfqUpdateDto {
    private String actor;
    private String rfqNumber;
    private String prNumber;
    private List<VendorRfqUpdateCommand.VendorRfqItemUpdateCommand> itemUpdateCommandList;
}
