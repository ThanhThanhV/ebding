package com.xdp.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.xdp.event.AuditTrailListener;
import com.xdp.event.ChangeBidStateListener;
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

import java.util.Date;

@EntityListeners({AuditTrailListener.class, ChangeBidStateListener.class})
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "payment_proposal_request")
@SQLDelete(sql = "UPDATE {h-schema}payment_proposal_request SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class PaymentProposalModel extends ExPersistableEntity<Long> implements WorkflowProcess {
    @Id
    @GenericGenerator(name = "id", strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
    private Long id;
    private Long companyId;
    private String state;
    private Long processInstanceId;
    private String request_code;
    private String request_name;
    private String reference_number;
    private String supplier_name;
    private String payment_terms;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date due_date_base;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date due_date;
    private String currency_code;
    private Double exchange_rate;
    @Column(columnDefinition = "TEXT")
    private String description;
    private int term;
}

