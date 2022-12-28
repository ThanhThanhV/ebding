package com.xdp.model;

import com.xdp.lib.models.PersistableEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;
import java.util.Date;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "policy_and_deploy")
public class PolicyAndDeploy extends PersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid",strategy = GenerationType.AUTO)
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String biddingId; // mã gói thầu
    private String decisionId; // mã quyết định
    private String estimateReason;
    private String base; // căn cứ ...
    private String vendor; // nhà thầu đề xuất
    private String deploymentTeamId;
    private String employeeId;
    private Integer time;
    private String state;
}
