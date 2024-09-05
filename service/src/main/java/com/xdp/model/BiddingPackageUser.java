package com.xdp.model;


import com.xdp.event.AuditTrailListener;
import com.xdp.lib.models.PersistableEntity;
import com.xdp.utils.enums.PolicyScopeEnum;
import com.xdp.utils.enums.RoleTypeEnum;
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
import java.util.Date;
@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "bidding_package_user")
@SQLDelete(sql = "UPDATE {h-schema}bidding_package_user SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class BiddingPackageUser extends ExPersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    // mã gói thầu
    private String code;
    private String userId;
    private String level = RoleTypeEnum.MEMBER.getValue(); // OWNER, LEADER, MEMBER, FOLLOW
    private String policyScope = PolicyScopeEnum.FOLLOW_PACKAGE.getValue();
}
