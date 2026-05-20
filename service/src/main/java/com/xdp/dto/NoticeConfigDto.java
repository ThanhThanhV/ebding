package com.xdp.dto;

import com.xdp.utils.StringFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class NoticeConfigDto {
    private String id;
    private String refType; // mặc định cấu hình cho gói thầu BiddingPackage
    private String condition; // loại hình thức lựa chọn nhà thầu
    private String code; // Mã cấu hình
    private String state; // trạng thái: CommonStateEnum: YES - active/ NO - disable
    private String createDate; // ngày tạo
    private List<NoticeConfigItemDto> items;
}
