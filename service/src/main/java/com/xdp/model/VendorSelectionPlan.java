package com.xdp.model;

import com.xdp.event.AuditTrailListener;
import com.xdp.event.ChangeBidStateListener;
import com.xdp.lib.annotation.IdSnowflake;
import com.xdp.lib.models.PersistableEntity;
import com.xdp.workflow.sdk.model.WorkflowProcess;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
@EntityListeners({AuditTrailListener.class, ChangeBidStateListener.class})
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "vendor_selection_plan")
@SQLDelete(sql = "UPDATE {h-schema}vendor_selection_plan  SET status = 0 WHERE id=? AND version = ?")
@SQLRestriction("status <> 0")
public class VendorSelectionPlan extends ExPersistableEntity<Long> implements WorkflowProcess {
    @Id
    @IdSnowflake
    @GeneratedValue(generator = "id")
    private Long id;


    private String biddingPackageCode;
    @Column(columnDefinition = "varchar(2000)")
    private String biddingPackageName;
    private String contractType;
    private BigDecimal totalAmount;
    private BigDecimal estimateCost;
    private String vendorSelectionMethod;
    private String authorizationLevel;
    private String vspState;
//    hinh thuc lua chon nha thau
    private String biddingType;
    @Column(columnDefinition = "varchar(2000)")
    private String fundResource;
    @Column(columnDefinition = "varchar(4000)")
    private String prNumbers;
    @Column(columnDefinition = "varchar(4000)")
    private String divisionRefNos;
//    thời gian thực hiện hợp đồng
    @Column(columnDefinition = "varchar(500)")
    private String durationOfContract;

    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant estimateStartTime;
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant startDate;
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant endDate;
    private Integer publishTimeNo;
    private String publishTimeUnit;
    private Integer partNumber;
    @Column(columnDefinition = "varchar(255)")
    private String reply;
    private String currencyCode;
    @Column(columnDefinition = "varchar(4000)")
    private String requiredProfile;
//    thoi han giao hang
    @Column(columnDefinition = "varchar(2000)")
    private String deliveryTerm;
//    thoi han bao hanh
//    @Column(columnDefinition = "varchar(2000)")
    private String warrantyPeriod;
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant signDay;
    @Column(columnDefinition = "varchar(4000)")
    private String otherContent; // quyết định hoặc tờ trình khác

    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant expectedReleaseTime; //thời gian dự kiến phát hành
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant expectedExpireTime; //thời gian dự kiến hết hạn nộp hồ sơ
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant expectedApproveTime; //thời gian dự kiến phê duyệt kết quả lựa chọn
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant expectedContractTime; //thời gian dự kiến ký kết hợp đồng
    private Long appraisalId;
    private String evaluateTime;

    //quy trình
    private Long processInstanceId;
    private String state;

    private Integer supplierAllocation;// Phân bố sản lương cho các nhà thầu cung cấp

}
