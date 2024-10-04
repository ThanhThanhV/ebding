package com.xdp.model;

import com.xdp.event.AuditTrailListener;
import com.xdp.lib.models.PersistableEntity;
import com.xdp.workflow.sdk.model.WorkflowProcess;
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
@Table(name = "adjust_invitation_document")
@SQLDelete(sql = "UPDATE {h-schema}adjust_invitation_document SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class AdjustInvitationDocument extends ExPersistableEntity<Long> implements WorkflowProcess {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String uuid;
    private Long id;
    private String application;

    @Column(columnDefinition = "varchar(500)")
    private String title;

    @Column(columnDefinition = "varchar(255)")
    private String biddingPackageCode;

    @Column(columnDefinition = "varchar(500)")
    private String biddingPackageName;

    private String vendorSelectionMethod; // phương thức lựa chọn: 1 túi, 2 túi
    private String biddingType; // hình thức

    @Column(columnDefinition = "varchar(4000)", length = 4000)
    private String letters; // danh sách công văn

    @Column(columnDefinition = "varchar(500)")
    private String additionalBaseOn; // căn cứ bổ sung

    private String state;

    @Column(columnDefinition = "varchar(255)")
    private String aidState;
    @Column
    private Long processInstanceId;
}
