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
@Table(name = "competitive_evaluation_selection")
@SQLDelete(sql = "UPDATE {h-schema}competitive_evaluation_selection SET status = 0 WHERE id=? AND version = ?")
@SQLRestriction("status <> 0")
public class CompetitiveEvaluationSelection extends ExPersistableEntity<Long> {

    @Id
    @IdSnowflake
    @GeneratedValue(generator = "id")
    private Long id;

    private Long evaluationId;
    private Integer step;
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
