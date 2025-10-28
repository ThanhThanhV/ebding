package com.xdp.model;

import com.xdp.dto.InvoiceDto;
import com.xdp.dto.PaymentInforDto;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import java.math.BigDecimal;
import java.util.List;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "paymentInfor")
@SQLDelete(sql = "UPDATE {h-schema}payment_infor  SET status = 0 WHERE id=? AND version = ?")
@Where(clause = "status <> 0")
public class PaymentInfor extends ExPersistableEntity<Long> {
    @Id
    @GenericGenerator(name = "id", strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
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

    private String createBy;
    private String updateBy;

    public PaymentInforDto toDto(PaymentInfor entity, List<InvoiceDto> invoiceDtoList) {
        PaymentInforDto dto = PaymentInforDto.builder()
                .id(entity.getId())
                .paymentInfoCode(entity.getPaymentInfoCode())
                .vendorId(entity.getVendorId())
                .orderType(entity.getOrderType())
                .paymentToVendor(entity.getPaymentToVendor())
                .invoiceDtoList(invoiceDtoList)
                .requiredDocument(entity.getRequiredDocument())
                .totalItemsAmount(entity.getTotalItemsAmount())
                .totalPaymentAmount(entity.getTotalPaymentAmount())
                .actualAmountToPay(entity.getActualAmountToPay())
                .remainingBalance(entity.getRemainingBalance())
                .note(entity.getNote())
                .createBy(entity.getCreateBy())
                .updateBy(entity.getUpdateBy())
                .build();
        return dto;
    }
}
