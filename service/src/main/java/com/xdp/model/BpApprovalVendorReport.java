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
@Table(name = "bp_approval_vendor_report")
public class BpApprovalVendorReport extends PersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String partCode;
    @Column(columnDefinition = "nvarchar(255)")
    private String remark;
    @Column(columnDefinition = "nvarchar(255)")
    private String summary;
    @Column(columnDefinition = "nvarchar(255)")
    private String extensionTerms;
    @Column(columnDefinition = "nvarchar(255)")
    private String paymentTerms;
    private String biddingPackageApprovalId;
    private String negotiationPass;
}
