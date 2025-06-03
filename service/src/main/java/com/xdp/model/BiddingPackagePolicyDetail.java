package com.xdp.model;

import com.xdp.event.AuditTrailListener;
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
@SQLDelete(sql = "UPDATE {h-schema}bidding_package_policy_detail  SET status = 0 WHERE id=? AND version = ?")
@Where(clause = "status <> 0")
public class BiddingPackagePolicyDetail extends ExPersistableEntity<Long> {
    @Id
    @GenericGenerator(name = "id", strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
    private Long id;
    private String biddingId; // mã gói thầu
    @Column(columnDefinition = "varchar(255)")
    private String deploymentTeamId;
    private String employeeId;
    @Column(columnDefinition = "varchar(255)")
    private String employeeName;
    @Column(columnDefinition = "varchar(255)")
    private String employeePart;
    @Column(columnDefinition = "varchar(255)")
    private String role;
    private Integer time;
    @Column(nullable = false)
    private Long biddingPackagePolicyId; // khóa phụ của chủ trương gói thầu
    @Column(columnDefinition = "varchar(4000)")
    private String description;
    private String gender;
    private String email;
    @Column(columnDefinition = "varchar(100)")
    private String hierarchyArea; // viết tắt đơn vị
    private String prNumber;
    private Long policyDeployForTeamId;
    private Boolean isSign;
    @Column(columnDefinition = "varchar(1000)")
    private String note;
    private String groupTeam;
    private String procurementRequestCode;
    private String requesterUid;
}
