package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class QuotationItemConfirmCommand implements Serializable {
    @NotBlank
    private String type;
    @NotBlank
    private String reOffer;
    @NotBlank
    private String vendorCode;
}
