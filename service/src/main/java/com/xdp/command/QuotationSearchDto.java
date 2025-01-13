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
    private List<String> vendorId;
    private List<String> itemId;
    private List<String> currencyId;
    private Date from;
    private Date to;
    private String sortByPrice;
}
