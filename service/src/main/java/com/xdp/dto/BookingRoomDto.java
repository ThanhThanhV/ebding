package com.xdp.dto;

import com.google.gson.Gson;
import com.xdp.utils.StringFormat;
import com.xdp.utils.enums.BiddingReportTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class BookingRoomDto {
    private String id;
    private String application;
    private String biddingPackageCode; // mã gói thầus
    private String biddingPackageState; // trạng thái
    private String userName; // tài khoản đăng ký (ko chứa email)
    private String ownerUserName; // username người chủ trì
    private String roomCode; // mã phòng
    private String summary; // tiêu đề
    private Instant fromDate; // từ ngày giờ
    private Instant toDate; // tới ngày giờ
    private Integer totalMembers; // tổng số ng tham dự
    private String note; // ghi chú
    private String externalUrl; // link cuộc họp online
    private String externalUrlType; // loại: Khác, MSTeam, CMS : BookingRoomUrlTypeEnum
    private String meetingVisitorEmails; // danh sách email tham dự
    private String members; // danh sách email tham dự
    private String reason; // nội dung, lý do
    private String state; // trạng thái : BookingRoomStateEnum
    private String sessionCode; // trạng thái : BookingRoomStateEnum
    private Instant createDate;

    public List<String> getMeetingVisitorEmails() {
        try {
            if (this.meetingVisitorEmails == null) {
                return null;
            }
            return StringFormat.parsToList(this.meetingVisitorEmails, ";");
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }
    public List<String> getMembers() {
        try {
            if (this.members == null) {
                return null;
            }
            return StringFormat.parsToList(this.members, ";");
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }
}
