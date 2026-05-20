package com.xdp.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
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
public class AttachmentsDto {
    private String url;
    private String name;
    private String is_sign;
    @JsonProperty("ID")
    private String ID;
    private String fileUrl;
    private String fileName;
}
