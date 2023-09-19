package com.xdp.dto;

import com.xdp.model.BiddingPackageVendor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class BpVendorMilestoneDto {
    private Long extensionTime;
    private Date closeDate;
    private String reportNumber;
    private Date reportNumberDate;
    private List<BiddingPackageVendor> biddingPackageVendors;

    public static List<BpVendorMilestoneDto> convert(final Map<Long, List<BiddingPackageVendor>> map, Map<Long, Date> close, Map<Long, String> reportNumber, Map<Long, Date> reportNumberDate) {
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
