package com.xdp.command;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class RemindJobCommand implements Serializable {
    private String id;
    private Number currentOrdinal;
    @JsonFormat(shape=JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private Date currentExecuteDate;
    private List<communicateChannelCommand> communicateChannels;
    private List<timeSlotCommand> timeSlots;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @Log4j2
    public static class timeSlotCommand implements Serializable {
        private Number ordinal; // 1,2,3
        @JsonFormat(shape=JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
        private Date executeDate;
        private String warningType; // normal: thông thường, warning: cảnh báo, urgent: khẩn cấp, overdue: quá hạn
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @Log4j2
    public static class communicateChannelCommand implements Serializable {
        private String channel; // email/web/firebase
        private String templateId; // id tới nội dung
    }
}
