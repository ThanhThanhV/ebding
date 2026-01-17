package com.xdp.model;

import com.xdp.dto.ContractItemDto;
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

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "contract_item")
@SQLDelete(sql = "UPDATE {h-schema}contract_item  SET status = 0 WHERE id=? AND version = ?")
@Where(clause = "status <> 0")
public class ContractItem extends ExPersistableEntity<Long> {
    @Id
    @GenericGenerator(name = "id", strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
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
    @Column(nullable = false)
    private Long contractId;
    private Long refId;

    public static ContractItemDto toDTO(ContractItem entity) {
        return ContractItemDto.builder()
                .id(entity.getId())
                .prCode(entity.getPrCode())
                .itemCode(entity.getItemCode())
                .itemName(entity.getItemName())
                .specifications(entity.getSpecifications())
                .quantity(entity.getQuantity())
                .unitCode(entity.getUnitCode())
                .currencyCode(entity.getCurrencyCode())
                .taxRate(entity.getTaxRate())
                .pricePerUnit(entity.getPricePerUnit())
                .amountBeforeTax(entity.getAmountBeforeTax())
                .amountAfterTax(entity.getAmountAfterTax())
                .contractId(entity.getContractId())
                .refId(entity.getRefId())
                .build();
    }

    public static ContractItem of(Long cid, String uid, ContractItemDto entity) {
        return ContractItem.builder()
                .id(entity.getId())
                .prCode(entity.getPrCode())
                .itemCode(entity.getItemCode())
                .itemName(entity.getItemName())
                .specifications(entity.getSpecifications())
                .quantity(entity.getQuantity())
                .unitCode(entity.getUnitCode())
                .currencyCode(entity.getCurrencyCode())
                .taxRate(entity.getTaxRate())
                .pricePerUnit(entity.getPricePerUnit())
                .amountBeforeTax(entity.getAmountBeforeTax())
                .amountAfterTax(entity.getAmountAfterTax())
                .contractId(entity.getContractId())
                .refId(entity.getRefId())
                .companyId(cid)
                .createBy(uid)
                .build();
    }
}
