package com.xdp.dto;

import com.xdp.model.BoRequestReportVendor;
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
public class BoRequestReportVendorDto {

    private Long extensionTime;
    private List<BoRequestReportVendorItemDto> boRequestReportVendors;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @Log4j2
    private static class BoRequestReportVendorItemDto {
        private List<String> biddingPackageVendorIds;
        private String type;
    }

    public static List<BoRequestReportVendorDto> convert(List<BoRequestReportVendor> boRequestReportVendors) {
        if (boRequestReportVendors == null || boRequestReportVendors.isEmpty()) {
            return new ArrayList<>();
        }
        Map<Long, List<BoRequestReportVendorItemDto>> map = new HashMap<>();

        for (BoRequestReportVendor item : boRequestReportVendors) {
            if (!map.containsKey(item.getExtensionTime())) {
                map.put(item.getExtensionTime(), new ArrayList<>());
            }
            BoRequestReportVendorItemDto itemDto = BoRequestReportVendorItemDto.builder()
                    .type(item.getType())
                    .build();
            if (!StringUtils.isEmpty(item.getBiddingPackageVendorIds())) {
                List<String> vendorIds = Arrays.asList(item.getBiddingPackageVendorIds().split(","));
                itemDto.setBiddingPackageVendorIds(vendorIds);
            }
            map.get(item.getExtensionTime()).add(itemDto);
        }
        List<BoRequestReportVendorDto> result = new ArrayList<>();
        for (Map.Entry<Long, List<BoRequestReportVendorItemDto>> entry : map.entrySet()) {
            BoRequestReportVendorDto dto = BoRequestReportVendorDto.builder()
                    .extensionTime(entry.getKey())
                    .boRequestReportVendors(entry.getValue())
                    .build();
            result.add(dto);
        }
        return result;
    }
}
