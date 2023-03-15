package com.xdp.dto;

import com.xdp.model.BiddingPackageLetterVendor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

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
    private List<String> biddingPackageVendorIds;
    private Integer status;

    public static List<BiddingPackageLetterVendorDto> convert(List<BiddingPackageLetterVendor> vendors) {
        if (vendors == null || vendors.isEmpty()) {
            return new ArrayList<>();
        }
        List<BiddingPackageLetterVendorDto> dtos = new ArrayList<>();
        for (BiddingPackageLetterVendor item : vendors) {
            BiddingPackageLetterVendorDto dto = BiddingPackageLetterVendorDto.builder()
                    .id(item.getId())
                    .companyId(item.getCompanyId())
                    .nthExtensionTime(item.getNthExtensionTime())
                    .biddingPackageLetterId(item.getBiddingPackageLetterId())
                    .status(item.getStatus())
                    .build();
            if (!StringUtils.isEmpty(item.getBiddingPackageVendorIds())) {
                List<String> vendorIds = Arrays.asList(item.getBiddingPackageVendorIds().split(","));
                dto.setBiddingPackageVendorIds(vendorIds);
            }
            dtos.add(dto);
        }
        return dtos;
    }
}
