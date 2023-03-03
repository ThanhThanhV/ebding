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
@Table(name = "bids_base_info")
public class BidsBaseInfo extends PersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String bidsOpenReportId;
    //    ma nha thau
    @Column(columnDefinition = "nvarchar(255)")
    private String vendorCode;

    @Column(columnDefinition = "nvarchar(255)")
    private String vendorShortName;

    @Column(columnDefinition = "nvarchar(255)")
    private String formalName;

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
    @Column(columnDefinition = "nvarchar(255)")
    private String bidAmount;

    //    giam gia
    @Column(columnDefinition = "nvarchar(255)")
    private String discountAmount;

    //    gia du thau sau giam gia
    @Column(columnDefinition = "nvarchar(255)")
    private String actualAmount;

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
}
