package com.xdp.command;

import camundajar.impl.scala.collection.mutable.HashMap;
import com.xdp.utils.ValidList;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import jakarta.persistence.Column;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class BookingRoomCreateOrUpdateCommand implements Serializable {
    private String id;
    @NotNull
    private String biddingPackageCode; // mã gói thầus
    @NotNull
    private String biddingPackageState; // trạng thái
    @NotNull
    private String userName; // tài khoản đăng ký (ko chứa email)
    private String ownerUserName; // username người chủ trì
    @NotNull
    private String roomCode; // mã phòng
    @NotNull
    private String summary; // tiêu đề
    @NotNull
    private Instant fromDate; // từ ngày giờ
    @NotNull
    private Instant toDate; // tới ngày giờ
    private Integer totalMembers; // tổng số ng tham dự
    private String note; // ghi chú
    private String externalUrl; // link cuộc họp online
    private String externalUrlType; // loại: Khác, MSTeam, CMS : BookingRoomUrlTypeEnum
    private String reason; // nội dung, lý do
//    private String state; // trạng thái : BookingRoomStateEnum
    private List<String> meetingVisitorEmails;// danh sách email tham dự
    private List<String> members;// danh sách account nhân viên tham gia
}
