package com.xdp.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.Column;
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
public class ContractItemDto {

    private Long id;
    private String prCode; // mã yêu cầu mua sắm
    private String itemCode;
    private String itemName;
    private String specifications; // thông số kỹ thuật
    private String quantity; // số lượng
    private String unitCode;// đơn vị tính
    private String currencyCode;// đơn vị tiền tệ
    private Double taxRate; // thuế
    private BigDecimal pricePerUnit; // đơn giá
    private BigDecimal amountBeforeTax; // thành tiền trước thuế
    private BigDecimal amountAfterTax; // thành tiền sau thuế
    private Long contractId;
    private Long refId;
}
