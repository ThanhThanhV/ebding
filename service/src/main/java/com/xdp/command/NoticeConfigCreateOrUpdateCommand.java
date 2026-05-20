package com.xdp.command;

import com.xdp.utils.ValidList;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class NoticeConfigCreateOrUpdateCommand implements Serializable {
    private String id;
    private String application;
    private String refType; // mặc định cấu hình cho gói thầu BiddingPackage
    private String condition; // loại hình thức lựa chọn nhà thầu
    private String code; // Mã cấu hình
//    private String state; // trạng thái: CommonStateEnum: YES - active/ NO - disable
    private ValidList<NoticeConfigItemCreateOrUpdateCommand> items;
}
