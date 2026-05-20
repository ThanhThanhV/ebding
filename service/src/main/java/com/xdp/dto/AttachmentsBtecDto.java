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
public class AttachmentsBtecDto {
    @JsonProperty("Id")
    private String Id;
    @JsonProperty("FileUrl")
    private String FileUrl;
    @JsonProperty("FileName")
    private String FileName;
}
