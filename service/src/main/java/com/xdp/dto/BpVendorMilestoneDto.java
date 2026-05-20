package com.xdp.dto;

import com.xdp.model.BiddingPackageVendor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;
import java.util.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class BpVendorMilestoneDto {
    private Long extensionTime;
    private Instant closeDate;
    private String reportNumber;
    private Instant reportNumberDate;
    private List<BiddingPackageVendor> biddingPackageVendors;

    public static List<BpVendorMilestoneDto> convert(final Map<Long, List<BiddingPackageVendor>> map, Map<Long, Instant> close, Map<Long, String> reportNumber, Map<Long, Instant> reportNumberDate) {
        if (map == null || map.isEmpty()) {
            return new ArrayList<>();
        }
        List<BpVendorMilestoneDto> dto = new ArrayList<>();
        for (Map.Entry<Long, List<BiddingPackageVendor>> entry : map.entrySet()) {
            BpVendorMilestoneDto item = BpVendorMilestoneDto.builder()
                    .extensionTime(entry.getKey())
                    .biddingPackageVendors(entry.getValue())
                    .reportNumber(reportNumber.get(entry.getKey()))
                    .reportNumberDate(reportNumberDate.get(entry.getKey()))
                    .build();
            if (close != null) {
                item.setCloseDate(close.get(entry.getKey()));
            }
            dto.add(item);
        }
        return dto;
    }
}
