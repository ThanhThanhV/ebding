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

//    public static List<BiddingPackageLetterVendorDto> convert(List<BiddingPackageLetterVendor> vendors) {
//        if (vendors == null || vendors.isEmpty()) {
//            return new ArrayList<>();
//        }
//        List<BiddingPackageLetterVendorDto> dtos = new ArrayList<>();
//        Map<Long, List<BpLetterVendorItemDto>> map = new HashMap<>();
//        for (BiddingPackageLetterVendor item : vendors) {
//            BiddingPackageLetterVendorDto dto = BiddingPackageLetterVendorDto.builder()
//                    .id(item.getId())
//                    .companyId(item.getCompanyId())
//                    .nthExtensionTime(item.getNthExtensionTime())
//                    .biddingPackageLetterId(item.getBiddingPackageLetterId())
//                    .status(item.getStatus())
//                    .build();
//
//            List<String> vendorIds = new ArrayList<>();
//            if (!StringUtils.isEmpty(item.getBiddingPackageVendorIds())) {
//               vendorIds = Arrays.asList(item.getBiddingPackageVendorIds().split(","));
//            }
//            if(!map.containsKey(item.getNthExtensionTime())){
//                map.put(item.getNthExtensionTime(), new ArrayList<>());
//            }
//            BpLetterVendorItemDto itemDto = BpLetterVendorItemDto.builder()
//                    .type(item.getType())
//                    .biddingPackageVendorIds(vendorIds)
//                    .build();
//            map.get(item.getNthExtensionTime()).add(itemDto);
//            for(Map.Entry<Long, List<BpLetterVendorItemDto>> entry : map.entrySet()){
//                for(BpLetterVendorItemDto bplvItem : entry.getValue()){
//                    if("BOUGHT".equals(bplvItem.getType())){
//
//                    }else if("SENT".equals(bplvItem.getType())){
//
//                    }
//                }
//                dto.setItems(entry.getValue());
//            }
//            dtos.add(dto);
//        }
//        return dtos;
//    }
}
