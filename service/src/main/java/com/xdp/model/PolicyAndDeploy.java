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
import java.util.Date;
import java.util.List;
@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "policy_and_deploy")
@SQLDelete(sql = "UPDATE {h-schema}policy_and_deploy  SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class PolicyAndDeploy extends ExPersistableEntity<Long> implements WorkflowProcess {
    @Id
    @GeneratedValue(generator = "uuid",strategy = GenerationType.AUTO)
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String uuid;

    @GenericGenerator(name = "id",strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
    private Long id;

    private String biddingId; // mã gói thầu
    @Column(columnDefinition = "varchar(255)")
    private String decisionId; // mã quyết định
    @Column(columnDefinition = "varchar(4000)")
    private String estimateReason;
    @Column(columnDefinition = "varchar(1000)")
    private String base; // căn cứ ...

    private String padState;
    @Column(columnDefinition = "varchar(2000)")
    private String cancelReason; //lí do hủy
    private String prNumber;
    private String ref;
    private String teams;
    @Column(columnDefinition = "varchar(4000)")
    private String description;
    private String type;
    @Column(columnDefinition = "varchar(1000)")
    private String title;
    @Column(columnDefinition = "varchar(1000)")
    private String authority;
    private String costEstimateRefNo;
    private Date costEstimateSigning;

    private String state; // trạng thái quy trình
    private Long processInstanceId; // id quy trình
}
