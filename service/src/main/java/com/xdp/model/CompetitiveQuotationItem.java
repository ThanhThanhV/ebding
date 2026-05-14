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
@Table(name = "competitive_quotation_item")
@SQLDelete(sql = "UPDATE {h-schema}competitive_quotation_item SET status = 0 WHERE id=? AND version = ?")
@Where(clause = "status <> 0")
public class CompetitiveQuotationItem extends ExPersistableEntity<Long> {

    @Id
    @GenericGenerator(name = "id", strategy = "com.xdp.lib.generator.SnowflakeId")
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
}
