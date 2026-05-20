package com.xdp.dto;

import com.xdp.command.BiddingPackageCreateUpdateCommand;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Set;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class BpCreateOrUpdateDto {
    private String biddingPackageCode;
    private String actor;
    private String prNumbers;
    private Set<String> changedPrNumbers;
    private List<BiddingPackageCreateUpdateCommand.BiddingPackageItemCreateCommand> items;
}
