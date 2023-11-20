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
import java.util.Date;
@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "bidding_report")
@SQLDelete(sql = "UPDATE {h-schema}bidding_report SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class BiddingReport extends ExPersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;

    private String code;

    @Column(columnDefinition = "nvarchar(255)")
    private String type; // BiddingReportTypeEnum

    private String state; // BiddingReportStateEnum

    @Column(columnDefinition = "nvarchar(255)")
    private String biddingPackageCode;

    @Column(columnDefinition = "nvarchar(500)")
    private String biddingPackageName;

    private String vendorSelectionMethod; // phương thức lựa chọn: 1 túi, 2 túi

    private Date emitDate; // ngày phát hành

    @Column(columnDefinition = "nvarchar(2000)", length = 2000)
    private String decisions; // danh sách quyết định

    @Column(columnDefinition = "nvarchar(1000)", length = 1000)
    private String letters; // danh sách công văn

    //   Kiến nghị của bên mời thầu về kết quả đánh giá hồ sơ đề xuất về kỹ thuật *
    @Column(columnDefinition = "nvarchar(2000)", length = 2000)
    private String propose; // Kiến nghị/ đề xuất

    @Column(columnDefinition = "nvarchar(2000)", length = 2000)
    private String negotiateContract; // Đàm phán hợp đồng, là mảng theo phần

    @Column(columnDefinition = "nvarchar(2000)", length = 2000)
    private String reason; // Lý do hủy thầu, thời gian đánh giá hồ sơ dự thầu

    private String biddingType;

    private String contractType;

    @Column(columnDefinition = "nvarchar(2000)", length = 2000)
    private String evaluationResult; // Nội dung đánh giá

    private String task;

    @Column(columnDefinition = "nvarchar(500)", length = 2000)
    private String evaluationDate; // thời gian đánh giá hồ sơ dự thầu
    @Column(columnDefinition = "nvarchar(2000)", length = 2000)
    private String additionalContent; // lý do
    private String reportNumber;
    @Column(columnDefinition = "nvarchar(4000)")
    private String evaluationMethods; //phương pháp đánh giá
    @Column(columnDefinition = "nvarchar(3000)")
    private String supplement;  // căn cứ bổ sung
    private String codeTBMT;

}