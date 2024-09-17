package com.xdp.model;

import com.xdp.event.AuditTrailListener;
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
import java.util.Date;

@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "procurement_plan")
@SQLDelete(sql = "UPDATE {h-schema}procurement_plan  SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class ProcurementPlan extends ExPersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;

    @Column(unique = true) // Ensure unique constraint at the application level
    private String procurementPlanCode;

    private String procurementPlanName;

    private String year;

    private BigDecimal estimatedAmount;

    private String fundingSourceId;//sua la lay id

    private String responsibleUnitId;//sua lai lay id

    private String createBy;

    private String updateBy;

    private Integer status;

    private Date createDate;

    private Date updateDate;
}
