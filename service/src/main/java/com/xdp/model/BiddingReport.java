package com.xdp.model;


import com.xdp.lib.models.PersistableEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;
import java.util.Date;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "bidding_report")
public class BiddingReport extends PersistableEntity<String> {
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

    @Column(columnDefinition = "nvarchar(2000)", length = 2000)
    private String propose; // Kiến nghị/ đề xuất

    @Column(columnDefinition = "nvarchar(2000)", length = 2000)
    private String reason; // Lý do hủy thầu

////    bao cao tham dinh HSDXKT/ HSDXTC/ ket qua LCNT
////    bao cao danh gia HSDXKT
//    private String techProposalReportNumber;
//
////    bao cao  danh gia HSDXTC
//    private String financeProposalReportNumber;
//
////    can cu quyet dinh chung
//    private String decisionAddGrounds;
//
////    can cu bo sung cua thong tin co ban
//    private String baseInfoAddGrounds;
//
////    Tóm tắt toàn bộ quá trình tổ chức lựa chọn nhà thầu
////    Báo cáo đánh giá HSĐXKT
//    private String techProEvaluationReport;
//
////    Tóm tắt toàn bộ quá trình tổ chức lựa chọn nhà thầu *
//    private String vendorSelectionSummary;
//
////   Kiến nghị của bên mời thầu về kết quả đánh giá hồ sơ đề xuất về kỹ thuật *
//    private String  bidSolicitorComment;
//
////    ý kiến của tổ thẩm định
//    private String appraisalTeamComment;
}
