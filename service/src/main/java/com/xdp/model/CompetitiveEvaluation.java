package com.xdp.model;

import com.xdp.lib.annotation.IdSnowflake;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.math.BigDecimal;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "competitive_evaluation")
@SQLDelete(sql = "UPDATE {h-schema}competitive_evaluation SET status = 0 WHERE id=? AND version = ?")
@SQLRestriction("status <> 0")
public class CompetitiveEvaluation extends ExPersistableEntity<Long> {

    @Id
    @IdSnowflake
    @GeneratedValue(generator = "id")
    private Long id;

    private String code;
    private String name;
    private String biddingPackageCode;
    private String biddingPackageName;
    private String state;
    private Long processInstanceId;
    private String description;
    private BigDecimal unitPrice;
    private BigDecimal totalPrice;
}
