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
@Table(name = "bidding_package_approval")
@SQLDelete(sql = "UPDATE {h-schema}bidding_package_approval SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class BiddingPackageApproval extends ExPersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String biddingPackageCode;

    @Column(columnDefinition = "nvarchar(500)")
    private String biddingPackageName;

    //    giá trị gói thầu
    private BigDecimal totalAmount;

    private String vendorSelectionMethod;

    //    hinh thuc lua chon nha thau
    private String biddingType;

    private Integer partNumber;

    //    nguồn vốn
    @Column(columnDefinition = "nvarchar(2000)")
    private String fundResource;

    //    gia du toan tung phan
    @Column(columnDefinition = "nvarchar(2000)")
    private String partialEstimateAmount;

    //    tieu de
    @Column(columnDefinition = "nvarchar(500)")
    private String title;

    //    can cu phap ly
    @Column(columnDefinition = "nvarchar(4000)")
    private String legalBase;

    //    can cu bo sung
    @Column(columnDefinition = "nvarchar(500)")
    private String additionalGrounds;

//    trang thai
    private String state;

//    thoi gian danh gia
    @Column(columnDefinition = "nvarchar(4000)")
    private String evaluationTime;

//    loai
    private String type;

    private String task;

    private String authorLevel;
}
