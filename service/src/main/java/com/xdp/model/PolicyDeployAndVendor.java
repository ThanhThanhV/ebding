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
@Table(name = "policy_deploy_and_vendor")
public class PolicyDeployAndVendor extends PersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid",strategy = GenerationType.AUTO)
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String biddingId; // mã gói thầu
    private String vendorId; // nhà thầu đề xuất
    private String vendorCode; // Mã nhà thầu đề xuất
    @Column(columnDefinition = "nvarchar(255)")
    private String vendorName; // Tên nhà thầu đề xuất
    private String vendorMail; // Mail nhà thầu đề xuất
    private String vendorPhone; // SĐT nhà thầu đề xuất
    @Column(columnDefinition = "nvarchar(255)")
    private String reportNumber;
    private Date reportDate;
    @Column(columnDefinition = "nvarchar(255)")
    private String reason;
    private String policyDeployId;
    private String taxIdentificationNumber;
}
