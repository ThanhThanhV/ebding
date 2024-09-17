package com.xdp.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.xdp.workflow.sdk.model.WorkflowProcess;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;

import java.math.BigDecimal;
import java.util.Date;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class ProcurementPlan extends ExPersistableEntity<Long> implements WorkflowProcess {
    @Id
    @GenericGenerator(name = "id",strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
    private Long id;
    @Column
    private String planName;
    @Column
    private String planCode;
    @Column
    private String year;
    @Column
    private BigDecimal estimatedAmount;
    @Column
    private String fundingSourceId;
    @Column
    private String responsibleUnitId;
    @Column
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss.SSS")
    private Date executionStartDate;
    @Column
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss.SSS")
    private Date executionEndDate;
    @Column
    private Long processInstanceId;
    @Column
    private String state;
}
