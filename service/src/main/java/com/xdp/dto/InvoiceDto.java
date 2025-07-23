package com.xdp.dto;

import com.xdp.model.InvoiceItem;
import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class InvoiceDto {
    private Long id;
    private String contractId;
//    private String purchaseRequisitionId;
    private String vendorId;
    private String purchaseRequisitionId;
    private Long purchaseOrderId;
    private String purchaseOrderCode;
    private String invoiceCode;
    private String invoiceName;
    private String invoiceNumber;
    private Date issueDate;
    private String currencyCode;
    private BigDecimal totalAmount;

    private BigDecimal totalItemsAmount;
    private BigDecimal totalTaxAmount;
    private BigDecimal totalPaymentAmount;
    private BigDecimal actualAmountToPay;

    //infor from paymentInfor
    private Date actualPaymentDate;
    private BigDecimal remainingBalance;
    private String paymentDescription;
    private String note;

    //retation
    private Long paymentInforId;
    List<InvoiceItem> invoiceItemListDto;

    //fm
    private String fundCode;
    private String requestUnitCode;
    private Long budgetSpendingId;

    private String symbol; // Ký hiệu hóa đơn
    private String electronicPath; // Đường dẫn hóa đơn điện tử
    private String lookupCode; // Mã tra cứu hóa đơn điện tử
    private Long processInstanceId;
    private String state;

    private String createBy;
    private String updateBy;
    private Date createDate;
    private Date modifiedDate;
}
