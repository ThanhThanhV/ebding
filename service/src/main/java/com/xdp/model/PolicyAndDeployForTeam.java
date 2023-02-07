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
@Table(name = "policy_and_deploy_for_team")
public class PolicyAndDeployForTeam extends PersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid",strategy = GenerationType.AUTO)
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    @Column(columnDefinition = "nvarchar(255)")
    private String decisionId; // mã quyết định
    @Column(columnDefinition = "nvarchar", length = 4000)
    private String estimateReason;
    @Column(columnDefinition = "nvarchar", length = 4000)
    private String base; // căn cứ ...
    private String prNumber;
}
