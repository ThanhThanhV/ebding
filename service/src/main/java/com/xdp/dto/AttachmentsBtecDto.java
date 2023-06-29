package com.xdp.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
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
public class AttachmentsBtecDto {
    @JsonProperty("Id")
    private String Id;
    @JsonProperty("FileUrl")
    private String FileUrl;
    @JsonProperty("FileName")
    private String FileName;
}
