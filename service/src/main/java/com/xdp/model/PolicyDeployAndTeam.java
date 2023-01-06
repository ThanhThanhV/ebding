package com.xdp.model;

import com.xdp.lib.models.PersistableEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "policy_deploy_and_team")
public class PolicyDeployAndTeam extends PersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid",strategy = GenerationType.AUTO)
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String biddingId; // mã gói thầu
    @Column(columnDefinition = "nvarchar")
    private String deploymentTeamId;
    private String employeeId;
    @Column(columnDefinition = "nvarchar")
    private String employeeName;
    @Column(columnDefinition = "nvarchar")
    private String employeePart;
    @Column(columnDefinition = "nvarchar")
    private String role;
    private Integer time;
    private String policyDeployId;
}
