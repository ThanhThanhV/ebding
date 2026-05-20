package com.xdp.command;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class RemindJobCommand implements Serializable {
    private String id;
    private Number currentOrdinal;
    @JsonFormat(shape=JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private Instant currentExecuteDate;
    private List<communicateChannelCommand> communicateChannels;
    private List<timeSlotCommand> timeSlots;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @Slf4j
    public static class timeSlotCommand implements Serializable {
        private Number ordinal; // 1,2,3
        @JsonFormat(shape=JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
        private Instant executeDate;
        private String warningType; // normal: thông thường, warning: cảnh báo, urgent: khẩn cấp, overdue: quá hạn
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @Slf4j
    public static class communicateChannelCommand implements Serializable {
        private String channel; // email/web/firebase
        private String templateId; // id tới nội dung
    }
}
