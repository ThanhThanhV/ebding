package com.xdp.dto;

import com.xdp.model.BoRequestReportVendor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class BoRequestReportVendorDto {
    private String id;
    private String bidOpenRequestReportId;
    private List<String> biddingPackageVendorIds;
    private String state;
    private Long extensionTime;
    private String type;
    private Integer status;
    private String createBy;
    private Date createDate;
    private String updateBy;
    private Date modifiedDate;
    private Long version;

    public static BoRequestReportVendorDto convert(BoRequestReportVendor boRequestReportVendor) {
        if (boRequestReportVendor == null) {
            return null;
        }
        BoRequestReportVendorDto dto = BoRequestReportVendorDto.builder()
                .id(boRequestReportVendor.getId())
                .bidOpenRequestReportId(boRequestReportVendor.getId())
                .state(boRequestReportVendor.getState())
                .extensionTime(boRequestReportVendor.getExtensionTime())
                .status(boRequestReportVendor.getStatus())
                .type(boRequestReportVendor.getType())
                .createBy(boRequestReportVendor.getCreateBy())
                .createDate(boRequestReportVendor.getCreateDate())
                .updateBy(boRequestReportVendor.getUpdateBy())
                .modifiedDate(boRequestReportVendor.getModifiedDate())
                .version(boRequestReportVendor.getVersion())
                .build();
        if(!StringUtils.isEmpty(boRequestReportVendor.getBiddingPackageVendorIds())){
            List<String> vendorIds = Arrays.asList(boRequestReportVendor.getBiddingPackageVendorIds().split(","));
            dto.setBiddingPackageVendorIds(vendorIds);
        }
        return dto;
    }

    public static List<BoRequestReportVendorDto> convert(List<BoRequestReportVendor> boRequestReportVendors) {
        if (boRequestReportVendors == null || boRequestReportVendors.isEmpty()) {
            return new ArrayList<>();
        }
        List<BoRequestReportVendorDto> result = new ArrayList<>();
        for(BoRequestReportVendor item : boRequestReportVendors){
            BoRequestReportVendorDto boRequestReportVendor = BoRequestReportVendorDto.builder()
                    .id(item.getId())
                    .bidOpenRequestReportId(item.getId())
                    .state(item.getState())
                    .extensionTime(item.getExtensionTime())
                    .status(item.getStatus())
                    .type(item.getType())
                    .createBy(item.getCreateBy())
                    .createDate(item.getCreateDate())
                    .updateBy(item.getUpdateBy())
                    .modifiedDate(item.getModifiedDate())
                    .version(item.getVersion())
                    .build();
            if(!StringUtils.isEmpty(item.getBiddingPackageVendorIds())){
                List<String> vendorIds = Arrays.asList(item.getBiddingPackageVendorIds().split(","));
                boRequestReportVendor.setBiddingPackageVendorIds(vendorIds);
            }
             result.add(boRequestReportVendor);
        }
        return result;
    }
}
