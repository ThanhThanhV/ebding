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
import java.util.Date;
@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "policy_deploy_and_vendor")
@SQLDelete(sql = "UPDATE {h-schema}policy_deploy_and_vendor  SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class PolicyDeployAndVendor extends ExPersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid",strategy = GenerationType.AUTO)
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String biddingId; // mã gói thầu
    private String vendorId; // nhà thầu đề xuất
    private String vendorCode; // Mã nhà thầu đề xuất
    @Column(columnDefinition = "varchar(255)")
    private String vendorName; // Tên nhà thầu đề xuất
    private String vendorMail; // Mail nhà thầu đề xuất
    private String vendorPhone; // SĐT nhà thầu đề xuất
    @Column(columnDefinition = "varchar(255)")
    private String reportNumber;
    private Date reportDate;
    @Column(columnDefinition = "text")
    private String reason;
    private Long policyDeployId;
    private String taxIdentificationNumber;
    private String procurementRequestCode;// dung trong to trien khai trong quan ly mua sam

    @Override
    public String getAuditParentRefKey() {
        return this.getPolicyDeployId().toString();
    }
}
