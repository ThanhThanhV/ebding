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
@Table(name = "policy_deploy_and_team")
@SQLDelete(sql = "UPDATE {h-schema}policy_deploy_and_team  SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class PolicyDeployAndTeam extends ExPersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid",strategy = GenerationType.AUTO)
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String biddingId; // mã gói thầu
    @Column(columnDefinition = "nvarchar(255)")
    private String deploymentTeamId;
    private String employeeId;
    @Column(columnDefinition = "nvarchar(255)")
    private String employeeName;
    @Column(columnDefinition = "nvarchar(255)")
    private String employeePart;
    @Column(columnDefinition = "nvarchar(255)")
    private String role;
    private Integer time;
    private String policyDeployId;
    @Column(columnDefinition = "nvarchar(4000)")
    private String description;
    private String gender;
    private String email;
    @Column(columnDefinition = "nvarchar(100)")
    private String hierarchyArea; // viết tắt đơn vị
    private String prNumber;
    private String policyDeployForTeamId;
    private Boolean isSign;
    @Column(columnDefinition = "nvarchar(1000)")
    private String note;
    private String groupTeam;

    @Override
    public String getAuditParentRefKey() {
        return this.getPolicyDeployId();
    }
}
