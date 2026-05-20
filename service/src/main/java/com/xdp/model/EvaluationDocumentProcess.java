package com.xdp.model;

import com.xdp.event.AuditTrailListener;
import com.xdp.lib.annotation.IdSnowflake;
import com.xdp.lib.models.PersistableEntity;
import com.xdp.workflow.sdk.model.WorkflowProcess;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@SQLRestriction("status <> 0")
public class EvaluationDocumentProcess extends PersistableEntity<Long> implements WorkflowProcess {

    @Id
    @IdSnowflake
    @GeneratedValue(generator = "id")
    private Long id;

    private String evaluationId;

    private String evaluationType;

    private String evaluationTypeId;

    private String biddingCode;

    private String vendor;

    private String state;

    private Long processInstanceId;

    private String edpState;

}
