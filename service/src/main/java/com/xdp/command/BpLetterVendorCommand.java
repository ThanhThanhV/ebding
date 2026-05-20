package com.xdp.command;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class BpLetterVendorCommand implements Serializable {
    private Long nthExtensionTime;
    private List<BpLetterVendorItems> items;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @Slf4j
    public static class BpLetterVendorItems implements Serializable {
//        BOUGHT - nha thau da mua ho so moi thau/ ho so yeu cau
//        SENT - nha thau da nop ho so du thau
        private String type;
        private List<String> biddingPackageVendorIds;
    }
}
