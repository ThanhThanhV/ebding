package com.xdp.model;

import com.xdp.event.AuditTrailListener;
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

@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "tender_notice_portal")
@SQLDelete(sql = "UPDATE {h-schema}tender_notice_portal  SET status = 0 WHERE id=? AND version = ?")
@SQLRestriction("status <> 0")
public class TenderNoticePortal extends ExPersistableEntity<String> {
    @Id

        @GeneratedValue
    @UuidGenerator
    private String id;
    private String type; // loại thông báo
    private String biddingCode;
    private String biddingName;
    private String biddingType;
    @Column(columnDefinition = "varchar(2000)")
    private String noticeName; //
    @Column(columnDefinition = "text")
    private String description;

    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant documentReleaseDate; // Thời điểm phát hành HSMT
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant bidClosingTime; // Thời điểm đóng thầu
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant bidOpeningTime; // Thời điểm mở thầu
    private String noticeTemplate; // Mẫu thông báo mời thầu
    @Column(columnDefinition = "varchar(2000)")
    private String noticeTitle; // Tiêu đề gói thầu đăng tải
    @Column(columnDefinition = "TEXT")
    private String noticeContent; // Tiêu đề gói thầu đăng tải
    @Column(columnDefinition = "text")
    private String noticeFillContent; // nội dung sau khi fill
}
