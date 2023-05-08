package com.xdp.dto;

import com.xdp.utils.StringFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class NoticeConfigDto {
    private String id;
    private String refType; // mặc định cấu hình cho gói thầu BiddingPackage
    private String condition; // loại hình thức lựa chọn nhà thầu
    private String code; // Mã cấu hình
    private String state; // trạng thái: CommonStateEnum: YES - active/ NO - disable
    private String createDate; // ngày tạo
    private List<NoticeConfigItemDto> items;
}
