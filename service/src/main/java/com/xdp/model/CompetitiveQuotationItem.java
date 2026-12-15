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
@Table(name = "competitive_quotation_item")
@SQLDelete(sql = "UPDATE {h-schema}competitive_quotation_item SET status = 0 WHERE id=? AND version = ?")
@SQLRestriction("status <> 0")
public class CompetitiveQuotationItem extends ExPersistableEntity<Long> implements ShoppingSectorAware {

    @Id
    @IdSnowflake
    @GeneratedValue(generator = "id")
    private Long id;

    private String quotationCode;
    private Long biddingItemId;
    private String itemName;
    private String itemCode;
    private String unit;
    private BigDecimal quantity;
    private BigDecimal salePrice;
    private String currencyCode;
    private String note;

    private String itemNameReplace;
    private String itemCodeReplace;
    private String vendorItemCode;  // Mã hàng theo NCC (nhập tay)
    private String vendorItemSpec;  // Tên quy cách hàng hóa theo NCC (nhập tay)

    private Long shoppingSectorId;

    @Override
    public String shoppingSectorItemCode() {
        return itemCode;
    }
}
