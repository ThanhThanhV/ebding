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
@Table(name = "bp_approval_vendor")
public class BpApprovalVendor extends PersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String vendorCode;
    @Column(columnDefinition = "nvarchar(255)")
    private String vendorName;
    //    xep hang
    private String rank;
    private String partCode;
    private String biddingPackageApprovalId;
    private Boolean negotiatingStatus;
    private Boolean approveStatus;
    private String state;
    //    pham vi cong viec
    @Column(columnDefinition = "nvarchar(500)")
    private String workContent;
    //    thoi gian thuc hien hop dong
    @Column(columnDefinition = "nvarchar(500)")
    private String executionTime;
    //    ket qua danh gia pham vi cong viec
    private String evaluationResult;
    //    ghi chu
    @Column(columnDefinition = "nvarchar(1000)")
    private String remark;
    //    ket luan
    @Column(columnDefinition = "nvarchar(1000)")
    private String summary;
    //    trang thai danh gia ky thuat
    private String techEvaluationStatus;
}
