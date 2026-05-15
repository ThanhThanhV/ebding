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
@Table(name = "competitive_evaluation_selection")
@SQLDelete(sql = "UPDATE {h-schema}competitive_evaluation_selection SET status = 0 WHERE id=? AND version = ?")
@Where(clause = "status <> 0")
public class CompetitiveEvaluationSelection extends ExPersistableEntity<Long> {

    @Id
    @GenericGenerator(name = "id", strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
    private Long id;

    private Long evaluationId;
    private String itemCode;
    private String itemName;
    private BigDecimal quantity;
    private String selectedVendorCode;
    private String itemCodeReplace;
    private String itemNameReplace;
    private String description;
    private BigDecimal unitPrice;
    private BigDecimal totalPrice;
    private String biddingPackageCode;
}
