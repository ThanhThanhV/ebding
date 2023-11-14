package com.xdp.model;

import com.xdp.lib.models.PersistableEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "bo_request_report_vendor")
@SQLDelete(sql = "UPDATE {h-schema}bo_request_report_vendor SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class BoRequestReportVendor extends ExPersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String bidOpenRequestReportId;
    private String biddingPackageVendorIds;
    //    trang thai cua nha thau: APPROVED,  IN_PROGRESS
//    APPROVED: nha thau da nop ho so
//    APPROVED,  IN_PROGRESS: nha thau da mua ho so
    private String state;
    //    danh sach nha thau nop HSMT/HSYC theo lan gia han thu bao nhieu
    private Long extensionTime;

    //    SENT: nha thau da nop HSMT/HSYC
    //    BOUGHT: nha thau mua HSMT/HSYC
    private String type;
}
