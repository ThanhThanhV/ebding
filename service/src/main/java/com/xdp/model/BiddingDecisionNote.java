package com.xdp.model;


import com.xdp.event.AuditTrailListener;
import com.xdp.lib.models.PersistableEntity;
import com.xdp.utils.StringFormat;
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
import java.util.List;
@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "bidding_decision_note")
@SQLDelete(sql = "UPDATE {h-schema}bidding_decision_note SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class BiddingDecisionNote extends ExPersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;

    private String code;

    @Column(columnDefinition = "nvarchar(255)")
    private String type; // BiddingReportTypeEnum

    private String state; // BiddingReportStateEnum

    private String partNumbers; // 0 - all, 1 - p1, 2 -p2, ..: có thể có nhiều --> ;ALL;1;2;3;

    @Column(columnDefinition = "nvarchar(255)")
    private String biddingPackageCode;

    @Column(columnDefinition = "nvarchar(500)")
    private String biddingPackageName;

    private String vendorSelectionMethod; // phương thức lựa chọn: 1 túi, 2 túi

    @Column(columnDefinition = "nvarchar(2000)", length = 2000)
    private String decisions; // danh sách quyết định -> là 1 list

    @Column(columnDefinition = "nvarchar(2000)", length = 2000)
    private String propose; // Kiến nghị/ đề xuất

    @Column(columnDefinition = "nvarchar(2000)", length = 2000)
    private String reason; // Lý do hủy thầu

    @Column(columnDefinition = "nvarchar(500)", length = 500)
    private String evaluationResult; // kết quả đánh giá

    @Column(columnDefinition = "nvarchar(500)", length = 500)
    private String suggest; // ý kiến, đề xuất , danh sách tổ chuyên gia và tổ thẩm định lựa chọn nhà thầu

    @Column(columnDefinition = "nvarchar(500)", length = 500)
    private String basedOn; // căn cứ theo

    @Column(columnDefinition = "nvarchar(1000)", length = 500)
    private String changeContent; // thay đổi --> là 1 list

    private String sentEmailVendors; // danh sách vendor được gửi mail

    private Boolean isCancelFull() {
        if (this.partNumbers == null) return false;

        List<String> partCodes = StringFormat.parsToList(this.partNumbers, ";");

        if (partCodes.contains("ALL") || partCodes.contains("all")) {
            return true;
        }
        return false;
    }
}
