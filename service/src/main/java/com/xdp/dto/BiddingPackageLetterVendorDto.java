package com.xdp.dto;

import com.xdp.model.BiddingPackageLetterVendor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class BiddingPackageLetterVendorDto {
    private String id;
    private Long companyId;
    private Long nthExtensionTime;
    private String biddingPackageLetterId;
    private Integer status;
    private List<BpLetterVendorItemDto> items;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @Slf4j
    public static class BpLetterVendorItemDto {
        private String type;
        private List<String> biddingPackageVendorIds;
    }
}
