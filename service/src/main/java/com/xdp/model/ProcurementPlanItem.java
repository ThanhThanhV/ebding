package com.xdp.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Where;

import java.math.BigDecimal;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Where(clause="status <> 0")
public class ProcurementPlanItem extends ExPersistableEntity<Long>{
    @Id
    @GenericGenerator(name = "id",strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
    private Long id;
    @Column
    private Long procurementPlanId;
    @Column
    private Long itemTypeId;
    @Column
    private BigDecimal total;
    @Column
    private String target;
    @Column
    private BigDecimal quantity;
    @Column
    private BigDecimal quantity2;
    @Column
    private BigDecimal quantity3;
    private Long itemId;
    private Long itemGroupId;
    private String description;
    private Long itemLevelId;

}
