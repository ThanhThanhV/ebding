package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class QuotationSearchDto {
    private List<String> state;
    private List<Long> itemId;
    private List<String> currencyId;
    private Date from;
    private Date to;
    private String sortByPrice;
    private List<String> vendorCode;
    private String search;
}
