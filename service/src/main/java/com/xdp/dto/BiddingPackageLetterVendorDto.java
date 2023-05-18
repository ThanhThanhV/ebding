package com.xdp.dto;

import com.xdp.model.BiddingPackageLetterVendor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang.StringUtils;

import java.util.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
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
    @Log4j2
    public static class BpLetterVendorItemDto {
        private String type;
        private List<String> biddingPackageVendorIds;
    }
}
