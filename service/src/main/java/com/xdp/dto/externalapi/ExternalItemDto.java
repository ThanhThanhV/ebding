package com.xdp.dto.externalapi;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ExternalItemDto {
    @JsonProperty("id")
    private Long id;
    @JsonProperty("itemName")
    private String name;
    @JsonProperty("itemCode")
    private String code;
    @JsonProperty("itemTypeId")
    private Long itemTypeId;
    @JsonProperty("itemGroupId")
    private Long itemGroupId;
    @JsonProperty("unitId")
    private String unitId;
}
