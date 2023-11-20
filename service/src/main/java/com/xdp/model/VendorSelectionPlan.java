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
import java.util.Date;
@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "vendor_selection_plan")
@SQLDelete(sql = "UPDATE {h-schema}vendor_selection_plan  SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class VendorSelectionPlan extends ExPersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String biddingPackageCode;
    @Column(columnDefinition = "nvarchar(2000)")
    private String biddingPackageName;
    private String contractType;
    private BigDecimal totalAmount;
    private BigDecimal estimateCost;
    private String vendorSelectionMethod;
    private String authorizationLevel;
    private String state;
//    hinh thuc lua chon nha thau
    private String biddingType;
    @Column(columnDefinition = "nvarchar(2000)")
    private String fundResource;
    @Column(columnDefinition = "nvarchar(4000)")
    private String prNumbers;
    @Column(columnDefinition = "nvarchar(4000)")
    private String divisionRefNos;
//    thời gian thực hiện hợp đồng
    @Column(columnDefinition = "nvarchar(500)")
    private String durationOfContract;
    @Column(columnDefinition = "nvarchar(500)")
    private String estimateStartTime;
    private Integer publishTimeNo;
    private String publishTimeUnit;
    private Integer partNumber;
    @Column(columnDefinition = "nvarchar(255)")
    private String reply;
    private String currencyCode;
    @Column(columnDefinition = "nvarchar(4000)")
    private String requiredProfile;
//    thoi han giao hang
    @Column(columnDefinition = "nvarchar(2000)")
    private String deliveryTerm;
//    thoi han bao hanh
    @Column(columnDefinition = "nvarchar(2000)")
    private String warrantyPeriod;
    private Date signDay;
    @Column(columnDefinition = "nvarchar(4000)")
    private String otherContent; // quyết định hoặc tờ trình khác
}
