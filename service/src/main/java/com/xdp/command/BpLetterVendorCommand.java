package com.xdp.command;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.io.Serializable;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class BpLetterVendorCommand implements Serializable {
    private Long nthExtensionTime;
    private List<String> biddingPackageVendorIds;
}
