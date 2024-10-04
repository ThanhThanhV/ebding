package com.xdp.model;

import com.xdp.event.AuditTrailListener;
import com.xdp.lib.models.PersistableEntity;
import com.xdp.workflow.sdk.model.WorkflowProcess;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import jakarta.persistence.*;
import java.util.Date;
@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "bid_open_request_report")
@SQLDelete(sql = "UPDATE {h-schema}bid_open_request_report SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class BidOpenRequestReport extends ExPersistableEntity<Long> implements WorkflowProcess {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String uuid;
    private Long id;

    @Column(columnDefinition = "varchar(255)")
    private String biddingPackageCode;

    @Column(columnDefinition = "varchar(500)")
    private String biddingPackageName;

    //    thoi diem dong thau
    private Date closeTime;

    //    thoi diem mo thau
    private Date openTime;

    //    thoi diem dong thau moi
    private Date newCloseTime;

    //    thoi diem mo thau moi
    private Date newOpenTime;

    //    hinh thuc lua chon nha thau
    private String biddingType;

    //    so lan gia han
    private Long extensionNumber;

    //    so don hang - so van thu
    @Column(columnDefinition = "varchar(4000)")
    private String divisionRefNos;

    private String state;

    //    danh sach don hang
    @Column(columnDefinition = "varchar(4000)")
    private String prNumbers;

    //    thoi diem dang tin len Portal
    private Date portalOnPublishDate;

    //    thoi diem phat hanh HSYC/HSMT
    private Date biddingDocumentPublish;

    //    noi dung bao cao
    @Column(columnDefinition = "varchar(255)")
    private String description;

    //    kien nghi/li do mo thau
    @Column(columnDefinition = "varchar(4000)")
    private String reason;

//    id cua to chuyen gia
    private String expertTeamId;

//    so quyet dinh phe duyet to chuyen gia
    @Column(columnDefinition = "varchar(255)")
    private String expertTeamApprovedRefNo;

//    Ý kiến của trưởng ban thương mại dịch vụ
    @Column(columnDefinition = "varchar(255)")
    private String noteLeader;

//    Phê duyệt của phó tổng giám đốc phụ trách thương mại dịch vụ
    @Column(columnDefinition = "varchar(255)")
    private String noteDeputyManager;

    @Column(columnDefinition = "varchar(2001)")
    private String noteBaseAndAdditional;

    //    cap tham quyen
    private String authorLevel;

    @Column(length = 100)
    private String reportNumber; // số báo cáo/biên bản
    @Column(columnDefinition = "varchar(255)")
    private String borrState;
    @Column
    private Long processInstanceId;

}
