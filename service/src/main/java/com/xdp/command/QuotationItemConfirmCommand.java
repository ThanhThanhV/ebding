package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class QuotationItemConfirmCommand implements Serializable {
    @NotBlank
    private String type;
    @NotBlank
    private String reOffer;
    @NotBlank
    private String vendorCode;
}
