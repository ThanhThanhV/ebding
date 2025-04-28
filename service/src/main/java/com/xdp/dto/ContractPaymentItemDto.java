package com.xdp.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.Column;
import jakarta.persistence.Lob;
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
public class ContractPaymentItemDto {

    private Long id;

    private Long contractId;

    private Integer paymentPhase; // Lần thanh toán (VD: Lần thanh toán thứ nhất, thứ hai...)

    private BigDecimal paymentAmount; // Số tiền thanh toán trong đợt này

    private BigDecimal paymentPercentage; // Tỷ lệ thanh toán so với tổng giá trị hợp đồng (%)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private Date paymentDeadline; // Thời hạn thanh toán của đợt này

    private String paymentNote; // Ghi chú thêm cho lần thanh toán này
}
