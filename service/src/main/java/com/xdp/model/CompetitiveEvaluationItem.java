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
@Table(name = "competitive_evaluation_price")
@SQLDelete(sql = "UPDATE {h-schema}competitive_evaluation_price SET status = 0 WHERE id=? AND version = ?")
@Where(clause = "status <> 0")
public class CompetitiveEvaluationItem extends ExPersistableEntity<Long> {

    @Id
    @GenericGenerator(name = "id", strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
    private Long id;

    private Long evaluationId;
    private String itemCode;
    private String itemName;
    private BigDecimal referencePrice;
    private BigDecimal referenceUnitPrice;
    private String vendorCode;
    private BigDecimal price;
    private BigDecimal quantity;
    private String itemCodeReplace;
    private String itemNameReplace;
    private Integer isHighlightBestPrice;
}
