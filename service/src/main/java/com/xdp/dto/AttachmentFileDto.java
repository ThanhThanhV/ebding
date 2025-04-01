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
public class AttachmentFileDto {
    private Long id;

    private String method;
    private String type;

    private String url;
    private String fileName;
    private Long parentId;
}
