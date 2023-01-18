package com.xdp.dto;

import com.xdp.command.BiddingPackageCreateUpdateCommand;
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
public class BpCreateOrUpdateDto {
    private String biddingPackageCode;
    private String actor;
    private String prNumbers;
    private List<BiddingPackageCreateUpdateCommand.BiddingPackageItemCreateCommand> items;
}
