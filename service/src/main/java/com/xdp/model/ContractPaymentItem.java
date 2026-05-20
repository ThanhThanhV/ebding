package com.xdp.model;

import com.xdp.dto.ContractPaymentItemDto;
import com.xdp.lib.annotation.IdSnowflake;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "contract_payment_item")
@SQLDelete(sql = "UPDATE {h-schema}contract_payment_item  SET status = 0 WHERE id=? AND version = ?")
@SQLRestriction("status <> 0")
public class ContractPaymentItem extends ExPersistableEntity<Long>{
    @Id
    @IdSnowflake
    @GeneratedValue(generator = "id")
    private Long id;

    private Long contractId;

    private Integer paymentPhase; // Lần thanh toán (VD: Lần thanh toán thứ nhất, thứ hai...)

    private BigDecimal paymentAmount; // Số tiền thanh toán trong đợt này

    private BigDecimal paymentPercentage; // Tỷ lệ thanh toán so với tổng giá trị hợp đồng (%)

    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant paymentDeadline; // Thời hạn thanh toán của đợt này

    private String paymentNote; // Ghi chú thêm cho lần thanh toán này

    public static ContractPaymentItemDto toDTO(ContractPaymentItem entity) {
        return ContractPaymentItemDto.builder()
                .id(entity.getId())
                .contractId(entity.getContractId())
                .paymentPhase(entity.getPaymentPhase())
                .paymentAmount(entity.getPaymentAmount())
                .paymentPercentage(entity.getPaymentPercentage())
                .paymentDeadline(entity.getPaymentDeadline())
                .paymentNote(entity.getPaymentNote())
                .build();
    }

    public static ContractPaymentItem of(Long cid, String uid, ContractPaymentItemDto entity) {
        return ContractPaymentItem.builder()
                .id(entity.getId())
                .contractId(entity.getContractId())
                .paymentPhase(entity.getPaymentPhase())
                .paymentAmount(entity.getPaymentAmount())
                .paymentPercentage(entity.getPaymentPercentage())
                .paymentDeadline(entity.getPaymentDeadline())
                .paymentNote(entity.getPaymentNote())
                .companyId(cid)
                .createBy(uid)
                .build();
    }


}
