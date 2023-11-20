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
@Table(name = "booking_room")
@SQLDelete(sql = "UPDATE {h-schema}booking_room SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class BookingRoom extends ExPersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String application;
    private String biddingPackageCode; // mã gói thầus
    private String biddingPackageState; // trạng thái
    private String userName; // tài khoản đăng ký (ko chứa email)
    private String ownerUserName; // username người chủ trì
    private String roomCode; // mã phòng
    @Column(columnDefinition = "nvarchar(1000)")
    private String summary; // tiêu đề
    private Date fromDate; // từ ngày giờ
    private Date toDate; // tới ngày giờ
    private Integer totalMembers; // tổng số ng tham dự
    @Column(columnDefinition = "nvarchar(1000)")
    private String note; // ghi chú
    private String externalUrl; // link cuộc họp online
    private String externalUrlType; // loại: Khác, MSTeam, CMS : BookingRoomUrlTypeEnum
    private String members; // danh sách account nhan vien tham gia
    private String meetingVisitorEmails; // danh sách email tham dự
    @Column(columnDefinition = "nvarchar(500)")
    private String reason; // nội dung, lý do
    private String state; // trạng thái : BookingRoomStateEnum
    private String sessionCode; // mã phòng trả về từ EO
}
