package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.math.BigDecimal;
import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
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
    private Date dateValidQuotation;
    private Long companyId;
    private String createBy;
    private Date createDate;
    private String updateBy;
    private Date modifiedDate;
    private Integer status;
}
