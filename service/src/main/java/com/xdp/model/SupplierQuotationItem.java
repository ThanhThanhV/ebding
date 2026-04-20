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
@Table(name = "supplier_quotation_item")
@SQLDelete(sql = "UPDATE {h-schema}supplier_quotation_item SET status = 0 WHERE id=? AND version = ?")
@Where(clause = "status <> 0")
public class SupplierQuotationItem extends ExPersistableEntity<Long> {

    @Id
    @GenericGenerator(name = "id", strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
    private Long id;

    private String quotationCode;   // FK về SupplierQuotation.quotationCode
    private Long biddingItemId;     // HHDV id từ gói mua sắm
    private String itemName;        // Tên hàng hóa
    private String itemCode;        // Mã hàng hóa
    private String unit;            // Đơn vị tính
    private BigDecimal quantity;    // Số lượng
    private BigDecimal salePrice;   // Giá bán của NCC
    private String currencyCode;    // Đơn vị tiền tệ
    private String note;
}
