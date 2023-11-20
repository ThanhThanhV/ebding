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
@Table(name = "bids_base_info")
@SQLDelete(sql = "UPDATE {h-schema}bids_base_info SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class BidsBaseInfo extends ExPersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String bidsOpenReportId;
    //    ma nha thau
    @Column(columnDefinition = "nvarchar(255)")
    private String vendorCode;

    @Column(columnDefinition = "nvarchar(255)")
    private String formalName;
    @Column(columnDefinition = "nvarchar(255)")
    private String shortName;

    //    so luong ban goc, ban chup ho so du thau
    @Column(columnDefinition = "nvarchar(255)")
    private String bidsOriginCopyNumber;

    //    hieu luc ho so du thau
    @Column(columnDefinition = "nvarchar(255)")
    private String effectiveBids;

    //    bao lanh du thau
    @Column(columnDefinition = "nvarchar(255)")
    private String bidGuarantee;

    //    thoi gian thuc hien hop dong
    @Column(columnDefinition = "nvarchar(255)")
    private String durationOfContract;

    //    gia du thau
    private BigDecimal bidAmount;

    //    giam gia
    private BigDecimal discountAmount;

    //    gia du thau sau giam gia
    private BigDecimal actualAmount;

    //    ghi chu
    @Column(columnDefinition = "nvarchar(255)")
    private String remark;

    //    van ban de nghi rut HSDT (neu co)
    @Column(columnDefinition = "nvarchar(255)")
    private String requestWithdrawalBids;

    //    tinh trang niem phong cua HSDT truoc khi mo
    @Column(columnDefinition = "nvarchar(255)")
    private String sealingStatusBids;

    //    ban goc HSDXKT/HSDXTC
    @Column(columnDefinition = "nvarchar(255)")
    private String originalInfo;

    //    so luong ban chup HSDXKT/HSDXTC
    @Column(columnDefinition = "nvarchar(255)")
    private String copyNumber;

    //    Thời gian có hiệu lực của HSDXKT/HSDXTC
    @Column(columnDefinition = "nvarchar(255)")
    private String validityPeriodProposal;

    //    Hình thức, giá trị và thời hạn hiệu lực của bảo đảm dự thầu
    @Column(columnDefinition = "nvarchar(255)")
    private String tenderGuaranteeInfo;

    //    Thời gian thực hiện hợp đồng ghi trong đơn dự thầu
    @Column(columnDefinition = "nvarchar(255)")
    private String contractExecutionTime;

    //    Tình trạng niêm phong của HSĐXTC
    @Column(columnDefinition = "nvarchar(255)")
    private String sealStatusFp;

    //    Điểm kỹ thuật của các HSDT được đánh giá đáp ứng yêu cầu về kỹ thuật
    @Column(columnDefinition = "nvarchar(255)")
    private String qualifiedTechnicalScore;

    //    Đơn dự thầu thuộc HSĐXTC
    @Column(columnDefinition = "nvarchar(255)")
    private String bidFormUnderFp;

    //    Thư gia hạn hiệu lực của HSDT
    @Column(columnDefinition = "nvarchar(255)")
    private String extensionLetter;

    private String partCode;
    @Column(columnDefinition = "nvarchar(1001)")
    private String note;
}
