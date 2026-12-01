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
@Table(name = "competitive_evaluation_price")
@SQLDelete(sql = "UPDATE {h-schema}competitive_evaluation_price SET status = 0 WHERE id=? AND version = ?")
@SQLRestriction("status <> 0")
public class CompetitiveEvaluationItem extends ExPersistableEntity<Long> {

    @Id
    @IdSnowflake
    @GeneratedValue(generator = "id")
    private Long id;

    private Long evaluationId;
    private Integer step;
    private String itemCode;
    private String itemName;
    private BigDecimal referencePrice;
    private BigDecimal referenceUnitPrice;
    private String vendorCode;
    private BigDecimal price;
    private BigDecimal quantity;
    private String itemCodeReplace;
    private String itemNameReplace;
    private String vendorItemCode;  // Mã hàng NCC nhập trên báo giá
    private String vendorItemSpec;  // Tên quy cách hàng hóa NCC nhập trên báo giá
    private Integer isHighlightBestPrice;
}
