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

@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "adjust_invitation_document_item")
@SQLDelete(sql = "UPDATE {h-schema}adjust_invitation_document_item SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class AdjustInvitationDocumentItem extends ExPersistableEntity<Long> {
    @Id
    @GenericGenerator(name = "id",strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
    private Long id;
    private String application;

    private Long adjustInvitationDocumentId;

    @Column(columnDefinition = "varchar(500)")
    private String positionInDocument; // vị trí trong tài liệu
    @Column(columnDefinition = "varchar(1000)")
    private String approvedContent; // Nội dung đã đc duyệt
    @Column(columnDefinition = "varchar(1000)")
    private String changeContent; // Nội dung điều chỉnh, thay đổi
    @Column(columnDefinition = "varchar(1000)")
    private String description; // ghi chú

    @Override
    public String getAuditParentRefKey() {
        return this.getAdjustInvitationDocumentId().toString();
    }
}
