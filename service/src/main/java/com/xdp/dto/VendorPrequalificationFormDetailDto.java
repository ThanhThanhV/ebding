package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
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
