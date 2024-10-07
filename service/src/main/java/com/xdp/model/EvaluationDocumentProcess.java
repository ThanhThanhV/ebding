package com.xdp.model;

import com.xdp.event.AuditTrailListener;
import com.xdp.lib.models.PersistableEntity;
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

@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "evaluation_document_process")
@SQLDelete(sql = "UPDATE {h-schema}evaluation_document_process SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class EvaluationDocumentProcess extends PersistableEntity<Long> implements WorkflowProcess {

    @Id
    @GenericGenerator(name = "id",strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
    private Long id;

    private String evaluationId;

    private String evaluationType;
    //
    private String biddingCode;

    private String vendor;

    private String state;

    private Long processInstanceId;

    private String edpState;

}
