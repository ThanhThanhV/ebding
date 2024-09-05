package com.xdp.model;

import com.xdp.event.AuditTrailListener;
import com.xdp.lib.models.PersistableEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import jakarta.persistence.*;
import java.math.BigDecimal;
@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "evaluation_document_detail")
@SQLDelete(sql = "UPDATE {h-schema}evaluation_document_detail SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class EvaluationDocumentDetail extends ExPersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String evaluationDocumentId;
    private String vendorCode;
    private String evaluationId;
    private String evaluationCode;
    private String pass;
    private Integer score;
    private Integer maxScore;
    private Integer minScore;
    @Column(columnDefinition = "varchar(500)")
    private String note;
    private BigDecimal value; //lưu về giá
    @Column(columnDefinition = "varchar(100)")
    private String text; //lưu về giá
    private String keyFinance;
    private String partCode;
    private Integer belong;
    private String parentNumber;
    private String indexNumber;

    @Override
    public String getAuditParentRefKey() {
        return this.getEvaluationDocumentId();
    }
}
