package com.xdp.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class PaymentTermDetailDto {
    @JsonProperty("Description")
    private String Description;
    @JsonProperty("Amount")
    private BigDecimal Amount;
    @JsonProperty("Note")
    private String Note;
}
