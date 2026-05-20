package com.xdp.model;


import com.xdp.event.ChangeBidStateListener;
import com.xdp.lib.annotation.IdSnowflake;
import com.xdp.workflow.sdk.model.WorkflowProcess;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.time.Instant;

@EntityListeners(ChangeBidStateListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "bidding_report")
@SQLDelete(sql = "UPDATE {h-schema}bidding_report SET status = 0 WHERE id=? AND version = ?")
@SQLRestriction("status <> 0")
public class BiddingReport extends ExPersistableEntity<Long> implements WorkflowProcess {
    @Id
    @IdSnowflake
    @GeneratedValue(generator = "id")
    private Long id;

    private String code;

    @Column(columnDefinition = "varchar(255)")
    private String type; // BiddingReportTypeEnum

    private String state; // BiddingReportStateEnum

    private String biddingPackageId;

    private String typeReport; // loại báo cáo

    @Column(columnDefinition = "varchar(255)")
    private String biddingPackageCode;

    @Column(columnDefinition = "varchar(500)")
    private String biddingPackageName;

    private String vendorSelectionMethod; // phương thức lựa chọn: 1 túi, 2 túi

    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant emitDate; // ngày phát hành

    @Column(columnDefinition = "text")
    private String decisions; // danh sách quyết định

    @Column(columnDefinition = "varchar(1000)", length = 1000)
    private String letters; // danh sách công văn

    //   Kiến nghị của bên mời thầu về kết quả đánh giá hồ sơ đề xuất về kỹ thuật *
    @Column(columnDefinition = "varchar(2000)", length = 2000)
    private String propose; // Kiến nghị/ đề xuất

//    @Column(columnDefinition = "text")
//    private String negotiateContract; // Đàm phán hợp đồng, là mảng theo phần

    @Column(columnDefinition = "text")
    private String negotiateContracts; // Đàm phán hợp đồng, là mảng theo phần

    @Column(columnDefinition = "varchar(2000)", length = 2000)
    private String reason; // Lý do hủy thầu, thời gian đánh giá hồ sơ dự thầu

    private String biddingType;

    private String contractType;

    @Column(columnDefinition = "text")
    private String evaluationResult; // Nội dung đánh giá

    private String task;

    @Column(columnDefinition = "varchar(500)", length = 2000)
    private String evaluationDate; // thời gian đánh giá hồ sơ dự thầu
    @Column(columnDefinition = "varchar(2000)", length = 2000)
    private String additionalContent; // lý do
    private String reportNumber;
    @Column(columnDefinition = "varchar(4000)")
    private String evaluationMethods; //phương pháp đánh giá
    @Column(columnDefinition = "varchar(3000)")
    private String supplement;  // căn cứ bổ sung
    private String codeTBMT;

    //quy trinh
    private String brState;
    private Long processInstanceId;

}