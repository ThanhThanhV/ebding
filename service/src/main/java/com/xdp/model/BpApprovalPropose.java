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
import java.math.BigDecimal;
@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "bp_approval_propose")
@SQLDelete(sql = "UPDATE {h-schema}bp_approval_propose SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class BpApprovalPropose extends ExPersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String biddingPackageApprovalId;
    private String partCode;
//    co dieu chinh du toan hay khong
    private Boolean changeEstimate;

    //    Nguồn vốn sử dụng cho giá trị vượt dự toán *
    @Column(columnDefinition = "nvarchar(500)")
    private String financeResource;

    //    Ghi chú
    @Column(columnDefinition = "nvarchar(500)")
    private String remark;

    //    thoi han bao hanh
    @Column(columnDefinition = "nvarchar(255)")
    private String warrantyTime;

//    ghi chu theo dieu chinh du toan
    @Column(columnDefinition = "nvarchar(500)")
    private String estimateRemark;

//    thoi gian thuc hien hop dong
    @Column(columnDefinition = "nvarchar(500)")
    private String executionTime;
    private String vendorCode;
    @Column(columnDefinition = "nvarchar(255)")
    private String vendorName;
    private String contractType;
    //        gia tri hop dong
    private BigDecimal generalTotalAmount;
    @Column(columnDefinition = "nvarchar(500)")
    private String generalTotalAmountInWord;
}
