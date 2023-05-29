package com.xdp.dto;

import com.xdp.command.VspPartCreateCommand;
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
public class VspPartCreateDto {
    private String actor;
    private String vendorSelectionPlanId;
    private String partCode;
    private String biddingPackageCode;
    private String vendorId;
    private Long tax;
    private String reOffer;
    private String type;
    private List<VspPartCreateCommand.VspItemCreateCommand> items;
}
