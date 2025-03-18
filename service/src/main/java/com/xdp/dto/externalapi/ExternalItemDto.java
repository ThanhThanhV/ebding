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
    private String itemName;
    @JsonProperty("itemCode")
    private String itemCode;
    @JsonProperty("itemTypeId")
    private Long itemTypeId;
    @JsonProperty("itemGroupId")
    private Long itemGroupId;

    @JsonProperty("unit")
    UnitDto unit;

    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class UnitDto {
        @JsonProperty("id")
        private Long id;

        @JsonProperty("unitName")
        private String unitName;
    }
}
