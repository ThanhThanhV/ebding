package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class QuotationItemDto {
    private Long id;
    private Long itemId;                                //HHDV
    private Long itemDedailsId;                         //HHDV thong so ky thuat
    private String unitId;                              //don vi tinh
    private BigDecimal price;                           //don gia
    private String currencyId;                          //don vi tien te
    private BigDecimal taxPrice;                        //thue
    private String note;                                //ghi chu
    private String vendorCode;
    private String quotationCode;                           //id cua me
    private Instant dateValidQuotation;
    private Long companyId;
    private String createBy;
    private Instant createDate;
    private String updateBy;
    private Instant modifiedDate;
    private Integer status;
}
