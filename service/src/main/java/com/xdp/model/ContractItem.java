package com.xdp.model;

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
}
