package com.xdp.dto;

import com.xdp.command.VspPartCreateCommand;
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
public class VspPartCreateDto {
    private String actor;
    private Long vendorSelectionPlanId;
    private String partCode;
    private String biddingPackageCode;
    private String vendorId;
    private Long tax;
    private String reOffer;
    private String type;
    private List<VspPartCreateCommand.VspItemCreateCommand> items;
}
