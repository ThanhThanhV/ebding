package com.xdp.model;

import com.xdp.event.AuditTrailListener;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import java.util.Date;

@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "tender_notice_portal")
@SQLDelete(sql = "UPDATE {h-schema}tender_notice_portal  SET status = 0 WHERE id=? AND version = ?")
@Where(clause = "status <> 0")
public class TenderNoticePortal extends ExPersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String type; // loại thông báo
    private String biddingCode;
    private String biddingName;
    private String biddingType;
    @Column(columnDefinition = "varchar(2000)")
    private String noticeName; //
    @Column(columnDefinition = "text")
    private String description;

    private Date documentReleaseDate; // Thời điểm phát hành HSMT
    private Date bidClosingTime; // Thời điểm đóng thầu
    private Date bidOpeningTime; // Thời điểm mở thầu
    private String noticeTemplate; // Mẫu thông báo mời thầu
    @Column(columnDefinition = "varchar(2000)")
    private String noticeTitle; // Tiêu đề gói thầu đăng tải
    @Column(columnDefinition = "TEXT")
    private String noticeContent; // Tiêu đề gói thầu đăng tải
    @Column(columnDefinition = "text")
    private String noticeFillContent; // nội dung sau khi fill
}
