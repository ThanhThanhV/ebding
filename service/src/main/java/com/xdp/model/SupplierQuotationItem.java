package com.xdp.model;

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

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "supplier_quotation_item")
@SQLDelete(sql = "UPDATE {h-schema}supplier_quotation_item SET status = 0 WHERE id=? AND version = ?")
@SQLRestriction("status <> 0")
public class SupplierQuotationItem extends ExPersistableEntity<Long> implements ShoppingSectorAware {

    @Id
    @IdSnowflake
    @GeneratedValue(generator = "id")
    private Long id;

    private String quotationCode;   // FK về SupplierQuotation.quotationCode
    private Long biddingItemId;     // HHDV id từ gói mua sắm
    private String itemName;        // Tên hàng hóa
    private String itemCode;        // Mã hàng hóa

    @Column
    private Long shoppingSectorId;
    private String vendorItemCode;  // Mã hàng theo NCC (nhập tay), khác mã hàng nội bộ itemCode
    private String vendorItemSpec;  // Tên quy cách hàng hóa theo NCC (nhập tay)
    private String unit;            // Đơn vị tính
    private BigDecimal quantity;    // Số lượng
    private BigDecimal salePrice;   // Giá bán của NCC
    private String currencyCode;    // Đơn vị tiền tệ
    private String note;
    /** Mã YCMS (cột "Đơn hàng" khi tạo PO) — theo hàng gói (divisionRefNo), BE tự điền khi lưu nếu FE không gửi. */
    private String prCode;

    @Override
    public String shoppingSectorItemCode() {
        return itemCode;
    }
}
