package com.xdp.dto;

import com.xdp.model.Invoice;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class PaymentInforDto {
    private Long id;
    private String paymentInfoCode;
    private String vendorId;
    private String orderType;
    private BigDecimal paymentToVendor;
    private String requiredDocument;

    //update
    private BigDecimal totalItemsAmount;
    private BigDecimal totalPaymentAmount;
    private BigDecimal actualAmountToPay;
    private BigDecimal remainingBalance;
    private String note;
    private List<InvoiceDto> invoiceDtoList;

    private String createBy;
    private String updateBy;
}
