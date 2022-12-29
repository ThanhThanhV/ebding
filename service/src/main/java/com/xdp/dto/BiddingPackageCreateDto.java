package com.xdp.dto;

import com.xdp.command.BiddingPackageCreateCommand;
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
public class BiddingPackageCreateDto {
    private String biddingPackageCode;
    private String actor;
    private List<BiddingPackageCreateCommand.BiddingPackageItemCreateCommand> items;
}
