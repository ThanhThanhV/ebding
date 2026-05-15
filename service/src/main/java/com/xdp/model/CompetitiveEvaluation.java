package com.xdp.model;

import com.xdp.workflow.sdk.model.WorkflowProcess;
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
@Table(name = "competitive_evaluation")
@SQLDelete(sql = "UPDATE {h-schema}competitive_evaluation SET status = 0 WHERE id=? AND version = ?")
@Where(clause = "status <> 0")
public class CompetitiveEvaluation extends ExPersistableEntity<Long> implements WorkflowProcess {

    @Id
    @GenericGenerator(name = "id", strategy = "com.xdp.lib.generator.SnowflakeId")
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
