package com.xdp.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class PaymentTermDetailDto {
    @JsonProperty("Description")
    private String Description;
    @JsonProperty("Amount")
    private BigDecimal Amount;
    @JsonProperty("Note")
    private String Note;
}
