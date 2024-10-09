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
import java.math.BigDecimal;
@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "bp_approval_vendor")
@SQLDelete(sql = "UPDATE {h-schema}bp_approval_vendor SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class BpApprovalVendor extends ExPersistableEntity<Long> {
    @Id
    @GenericGenerator(name = "id",strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
    private Long id;
//    ma nha thau
    private String vendorCode;

//    ten nha thau
    @Column(columnDefinition = "varchar(255)")
    private String vendorName;
    //    xep hang
    private String rank;
//    ma phan cua goi thau
    private String partCode;

    private Long biddingPackageApprovalId;

//    trang thai dam phan
    private Boolean negotiatingStatus;

//    nha thau kien nghi trung thau
    private Boolean approveStatus;

//    trang thai
    private String state;

    //    pham vi cong viec
    @Column(columnDefinition = "varchar(500)")
    private String workContent;

    //    thoi gian thuc hien hop dong
    @Column(columnDefinition = "varchar(500)")
    private String executionTime;

    //    ket qua danh gia pham vi cong viec
    private String evaluationResult;

    //    trang thai danh gia ky thuat
    private String techEvaluationStatus;

//    value = SUCCESS => nha thau kien nghi trung thau
//    value != FAIL => nha thau ko trung thau
    private String negotiationPass;

    private BigDecimal quotationPrice;
}
