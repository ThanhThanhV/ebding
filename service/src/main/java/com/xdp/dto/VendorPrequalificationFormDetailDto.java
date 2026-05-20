package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class VendorPrequalificationFormDetailDto {
    private Long id;
    private String ratingCategory;
    private String criteria;
    private String type;
    private String url;
    private Boolean isPassed;
    private Long vendorPrequalificationFormId;
//    private AttachmentFileDto attachmentFileDto;
}
