package com.xdp.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "nego_part")
@SQLDelete(sql = "UPDATE {h-schema}nego_part  SET status = 0 WHERE uuid=? AND version = ?")
@Where(clause = "status <> 0")
public class NegoPart extends ExPersistableEntity<Long>{
    @Id
    @GenericGenerator(name = "id", strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
    private Long id;
    private String partCode;
    private Long generalTotalAmount;
    private Long generalPreAmount;
    private Long packCost;
    private Long otherCost;
    private Boolean reOffer;
    private Boolean confirmed;
    private Integer totalSale;
    private String accept;
    private String executedContract;
    private String warrantyPeriod;
    private Long negotiationContractReportId;
}
