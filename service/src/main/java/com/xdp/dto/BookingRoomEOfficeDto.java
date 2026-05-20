package com.xdp.dto;

import com.xdp.utils.StringFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class BookingRoomEOfficeDto {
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

    public List<String> getMeetingVisitorEmails() {
        try {
            if (this.meetingVisitorEmails == null) {
                return new ArrayList<>();
            }
            return StringFormat.parsToList(this.meetingVisitorEmails, ";");
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return new ArrayList<>();
        }
    }
    public List<String> getMembers() {
        try {
            if (this.members == null) {
                return new ArrayList<>();
            }
            List<String> orgMember = StringFormat.parsToList(this.members, ";");
            return orgMember.stream().map(item -> {
                String[] tmp = item.split("@");
                return tmp[0];
            }).collect(Collectors.toList());
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return new ArrayList<>();
        }
    }

    public String getFromDate() {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
        return formatter.format(fromDate).toString();
    }

    public String getToDate() {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
        return formatter.format(toDate).toString();
    }

    public String getUserName() {
        String[] tmp = this.userName.split("@");
        return tmp[0];
    }
    public String getOwnerUserName() {
        String owner = this.ownerUserName;
        if (this.ownerUserName == null) owner = this.userName;
        String[] tmp = owner.split("@");
        return tmp[0];
    }
}
