package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class QuotationSearchDto {
    private List<String> state;
    private List<Long> itemId;
    private List<String> currencyId;
    private Instant from;
    private Instant to;
    private String sortByPrice;
    private List<String> vendorCode;
    private String search;
}
