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
public class AttachmentsDto {
    private String url;
    private String name;
    private String is_sign;
    @JsonProperty("ID")
    private String ID;
    private String fileUrl;
    private String fileName;
}
