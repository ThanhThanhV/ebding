package com.xdp.model;

import com.xdp.lib.models.PersistableEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "bid_open_request_report")
public class BidOpenRequestReport extends PersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String biddingPackageCode;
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
    private String divisionRefNos;
    private String state;
    //    danh sach don hang
    private String prNumbers;
    //    thoi diem dang tin len Portal
    private Date portalOnPublishDate;
    //    thoi diem phat hanh HSYC/HSMT
    private Date biddingDocumentPublish;
    //    noi dung bao cao
    private String description;
    //    kien nghi/li do mo thau
    private String reason;
}
