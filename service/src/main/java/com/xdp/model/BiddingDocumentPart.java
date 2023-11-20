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

import javax.persistence.*;
@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "bidding_document_part")
@SQLDelete(sql = "UPDATE {h-schema}bidding_document_part SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class BiddingDocumentPart extends ExPersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private Integer number;
    private String biddingDocumentId;
    @Column(columnDefinition = "nvarchar(255)")
    private String part;
    @Column(columnDefinition = "nvarchar(255)")
    private String processTime;
    private String coverValue;
    @Column(columnDefinition = "nvarchar(500)")
    private String coverUnit;

    @Override
    public String getAuditParentRefKey() {
        return this.getBiddingDocumentId();
    }
}
