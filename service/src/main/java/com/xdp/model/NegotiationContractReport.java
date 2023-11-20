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
@Table(name = "negotiation_contract_report")
@SQLDelete(sql = "UPDATE {h-schema}negotiation_contract_report  SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class NegotiationContractReport extends ExPersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String type; // loại công văn đàm phán, biên bản đàm phán hợp đồng, báo cáo kết quả đàm phán 1 2
    private String biddingCode;
    @Column(columnDefinition = "nvarchar(500)")
    private String biddingName;
    @Column(columnDefinition = "nvarchar(500)")
    private String vendorSelectionMethod;//phương thức lựa chọn nhà thầu
    @Column(columnDefinition = "nvarchar(500)")
    private String vendorSelectionType;//hình thức lựa chọn nhà thầu
    private String priceBidding;//giá gói thầu
    @Column(columnDefinition = "nvarchar(500)")
    private String typeContract;// loại hợp đồng
    @Column(columnDefinition = "nvarchar(255)")
    private String timeExecute;// thời gian thực hiện hợp đồng
    @Column(columnDefinition = "nvarchar(MAX)")
    private String expertTeam; // tổ chuyên gia --> lưu json
    @Column(columnDefinition = "nvarchar(MAX)")
    private String decision; // cơ sở pháp lý --> lưu json
    private String state;
    @Column(columnDefinition = "nvarchar(MAX)")
    private String teamSign; // thống nhất kí tên --> lưu json
    private String vendorCode; // thống nhất kí tên --> lưu json
    @Column(columnDefinition = "nvarchar(500)")
    private String negotiationBuyer; //thành phần tham gia 2 --> lưu json
    @Column(columnDefinition = "nvarchar(500)")
    private String negotiationVendorName;
    @Column(columnDefinition = "nvarchar(500)")
    private String negotiationVendor; // thành phần đàm phán 1 2 3 --> lưu json
//    luu uuid lien quan huy thau danh gia lai
    private String task;
    private String versionBidding;
    private Date negotiationDate;
    @Column(length = 100)
    private String reportNumber;
    @Column(columnDefinition = "nvarchar(3000)")
    private String supplement;  // căn cứ bổ sung
}
