package com.xdp.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.util.Date;

@Data
@SuperBuilder
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class PurchaseOrderInfoDTO {
    private String vendorCode;
    private String poNumber;
    private String purchaseOrderName;
    private String contractNumber;
    private BigDecimal totalValueAfterTax;
    private String currencyCode;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ssXXX")
    private Date purchaseOrderDate;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ssXXX")
    private Date expectedTransactionDate;

    private String bankCode;
    private String bankName;
    private String bankNumber;
    private String vendorName;
    private String poStatus;
}