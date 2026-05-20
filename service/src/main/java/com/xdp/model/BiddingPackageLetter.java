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

import java.time.Instant;

/**
 * Công văn mời chào thầu/ mời chào giá
 * Báo cáo công văn gia hạn
 */
@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "bidding_package_letter")
@SQLDelete(sql = "UPDATE {h-schema}bidding_package_letter SET status = 0 WHERE id=? AND version = ?")
@SQLRestriction("status <> 0")
public class BiddingPackageLetter extends ExPersistableEntity<Long> implements WorkflowProcess {
    //    bang luu thong tin cua cong van moi chao thau, moi chao gia, bao cao cong van xin gia han
    @Id
    @IdSnowflake
    @GeneratedValue(generator = "id")
    private Long id;;
    private String code;
    //    noi dung cong van
    @Column(columnDefinition = "varchar(255)")
    private String description;
    private String biddingPackageCode;
    //    ten goi thau
    @Column(columnDefinition = "varchar(500)")
    private String biddingPackageName;
    //    thoi diem dong thau
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant closedBiddingDate;
    //    thoi diem dong thau moi
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant newCloseBiddingDate;
    //    thoi diem mo thau
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant openedBiddingDate;
    //    thoi diem mo thau moi
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant newOpenedBiddingDate;
    //    gia tri dam bao du thau
    private String bidCoverValue;
    //ma loai tien te theo ho so moi thau/ ho so yeu cau
    private String bidCoverUnit;
    //    noi nhan
    @Column(columnDefinition = "varchar(255)")
    private String recipient;

    // thời gian hiệu lực của HSDT/HSDX
    private Long effectiveBiddingDocumentTime;
    // đơn vị hiệu lực của HSDT/HSDX
    private String effectiveBiddingDocumentUnit;

    // thời gian hiệu lực của HSDT/HSDX moi
    private Long newEffectiveBiddingDocumentTime;
    // đơn vị hiệu lực của HSDT/HSDX moi
    private String newEffectiveBiddingDocumentUnit;

    // hiệu lực của đảm bảo dự thầu
    private Long bidEffectiveCoverTime;
    //    don vi cua hieu luc cua dam bao du thau
    private String bidEffectiveCoverUnit;

    // hiệu lực của đảm bảo dự thầu moi
    private Long newBidEffectiveCoverTime;
    //    don vi cua hieu luc cua dam bao du thau moi
    private String newBidEffectiveCoverUnit;

    //    don vi tien te
    private String currencyCode;
    //    don vi mua hang
    private String buyerUnit;
    //    ghi chu
    @Column(columnDefinition = "varchar(1000)")
    private String remark;
    //    loai cong van
    private String type;
    private String state;
    //    thoi diem giao hang
    @Column(columnDefinition = "varchar(255)")
    private String deliveryRequirement;

    //    dia diem giao hang
    @Column(columnDefinition = "varchar(255)")
    private String addressRequirement;

    //    yeu cau ve thoi han thanh toan
    @Column(columnDefinition = "varchar(255)")
    private String deadlinePaymentRequirement;

    //    ghi chu cua yeu cau chao gia
    @Column(columnDefinition = "text")
    private String rfqRemark;

    //    thoi diem hen han nop bao gia
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant deadlineRfqReply;

    //    hieu luc bao gia
    private Integer effectiveRfqTime;

    //    thoi diem cung cap mat khau
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant passwordSupplyTime;

    private String contractType;

    //    dia diem nhan
    @Column(columnDefinition = "text")
    private String receiveLocation;

    //    lien he
    @Column(columnDefinition = "text")
    private String contact;

    //    thoi diem dang tin len Portal
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant portalOnPublishDate;

    // lý do
    @Column(columnDefinition = "varchar(500)")
    private String extensionReason;

    // số lần gia hạn
    private Long extensionNumber;

    //    noi dung bao cao
    @Column(columnDefinition = "varchar(255)")
    private String report;

    //    hinh thuc lua chon nha thau
    private String biddingType;

    //    so don hang
    @Column(columnDefinition = "varchar(4000)")
    private String divisionRefNos;

    //    danh sach don hang
    @Column(columnDefinition = "varchar(4000)")
    private String prNumbers;
    @Column(columnDefinition = "varchar(4000)")
    private String noteLeader;
    @Column(columnDefinition = "varchar(4000)")
    private String noteDeputyManager;
    //    cap tham quyen
    private String authorLevel;

    // so quyet dinh phe duyet to chuyen gia
    @Column(columnDefinition = "varchar(255)")
    private String expertTeamApprovedRefNo;
    @Column(columnDefinition = "varchar(2001)")
    private String noteBaseAndAdditional;

    //    thoi diem phat hanh HSYC/HSMT
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant biddingDocumentPublish;
    @Column(length = 100)
    private String reportNumber; // số báo cáo/biên bản
    private String vendorDtos; // số báo cáo/biên bản

    private String submitApplicationMethod; //hinh thuc nop ho so TD

    @Column(columnDefinition = "varchar(255)")
    private String bplState;
    @Column
    private Long processInstanceId;
}
