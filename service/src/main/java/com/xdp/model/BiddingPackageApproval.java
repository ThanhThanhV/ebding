package com.xdp.model;

import com.xdp.event.AuditTrailListener;
import com.xdp.lib.annotation.IdSnowflake;
import com.xdp.lib.models.PersistableEntity;
import com.xdp.workflow.sdk.model.WorkflowProcess;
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

@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "bidding_package_approval")
@SQLDelete(sql = "UPDATE {h-schema}bidding_package_approval SET status = 0 WHERE id=? AND version = ?")
@SQLRestriction("status <> 0")
public class BiddingPackageApproval extends ExPersistableEntity<Long> implements WorkflowProcess {
    @Id
    @IdSnowflake
    @GeneratedValue(generator = "id")
    private Long id;

    private String biddingPackageCode;

    @Column(columnDefinition = "varchar(500)")
    private String biddingPackageName;

    //    giá trị gói thầu
    private BigDecimal totalAmount;

    private String vendorSelectionMethod;

    //    hinh thuc lua chon nha thau
    private String biddingType;

    private Integer partNumber;

    //    nguồn vốn
    @Column(columnDefinition = "varchar(2000)")
    private String fundResource;

    //    gia du toan tung phan
    @Column(columnDefinition = "varchar(2000)")
    private String partialEstimateAmount;

    //    tieu de
    @Column(columnDefinition = "varchar(500)")
    private String title;

    //    can cu phap ly
    @Column(columnDefinition = "varchar(4000)")
    private String legalBase;

    //    can cu bo sung
    @Column(columnDefinition = "varchar(2000)")
    private String additionalGrounds;

//    trang thai
    private String state;

//    thoi gian danh gia
    @Column(columnDefinition = "varchar(4000)")
    private String evaluationTime;

//    loai
    private String type;

    private String task;

    private String authorLevel;

    //quy trinh
    private String bpaState;
    private Long processInstanceId;

    private String prCode;
    private String contractCode;
    private String itemHHDV;
    private String itemExplanation;
    private String itemHdType;
    private String contractNumber;
    private String executionTime;
    private String reason;
    private String vendorId;
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant startDate;
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant endDate;
    private String currencyId;
    private BigDecimal totalValueBeforeTax;
    private BigDecimal taxAmount;
    private BigDecimal totalValueAfterTax;
    private String paymentTerms;
}
