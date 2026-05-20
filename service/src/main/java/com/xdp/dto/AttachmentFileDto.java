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
public class AttachmentFileDto {
    private Long id;

    private String method;
    private String type;

    private String url;
    private String fileName;
    private Long parentId;
}
