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
@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "bids_open_report")
@SQLDelete(sql = "UPDATE {h-schema}bids_open_report SET status = 0 WHERE id=? AND version = ?")
@SQLRestriction("status <> 0")
public class BidsOpenReport extends ExPersistableEntity<Long> implements WorkflowProcess {
//    bien ban mo ho so du thau/ ho so de xuat, ho so de xuat ky thuat, ho so de xuat tai chinh, mo ho so chao lai gia
    @Id
    @IdSnowflake
    @GeneratedValue(generator = "id")
    private Long id;
    //    ma goi thau
    private String biddingPackageCode;

    //    ten goi thau
    @Column(columnDefinition = "varchar(500)")
    private String biddingPackageName;

    //    hinh thuc lua chon nha thau
    @Column(columnDefinition = "varchar(255)")
    private String biddingType;

    //    dia diem mo thau
    @Column(columnDefinition = "varchar(255)")
    private String openAddress;

    //    hinh thu mo thau: truc tuyen online, truc tiep direct
    @Column(columnDefinition = "varchar(255)")
    private String openMethod;

    //    thoi diem dong thau
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant closeTime;

    //    thoi diem mo thau
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant openTime;

    //    thoi gian tiep nhan HSDT/HSDX
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant receiveTime;

    //    thoi gian ket thuc mo thau
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant openCompleteTime;

    //    3 loai: ho so du thau, ho so de xuat ky thuat, ho so de xuat tai chinh
    private String type;

    private String state;

    private String currencyCode;

    //    Số quyết định phê duyệt danh sách nhà thầu đạt HSĐXKT
    @Column(columnDefinition = "varchar(255)")
    private String decisionRefNo;

    //  Ngày ban hành quyết định
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant approvedDate;

    //    Cấp thẩm quyền phê duyệt
    private String authorizationLevel;

//    danh sach nha thau nop ho so chao lai gia
    @Column(columnDefinition = "text")
    private String reOfferVendors;

    //    ĐẠI DIỆN VP HĐQT
    @Column(columnDefinition = "text")
    private String officeRepresentatives;

//    luu id cua task thuc hien huy danh gia cua goi thau
    private String task;

//    luu re offer (groupVersion = reOffer) lien quan den chao lai gia khi tao moi bien ban mo ho so chao lai gia
    private String reOffer;

//    danh sách nhà thầu nộp hồ sơ dự thầu
    @Column(columnDefinition = "text")
    private String vendorSubmissions;
    @Column(length = 100)
    private String reportNumber; // số báo cáo/biên bản

    private String borState;
    private Long processInstanceId;

}
