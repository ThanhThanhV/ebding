package com.xdp.dto;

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
public class RemindJobDto {
    private String id;
    private Number currentOrdinal;
    private Date currentExecuteDate;
    private List<communicateChannel> communicateChannels;
    private List<timeSlot> timeSlots;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @Log4j2
    public static class timeSlot {
        private Number ordinal; // 1,2,3
        private Date executeDate;
        private String warningType; // normal, warning,
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @Log4j2
    public static class communicateChannel {
        private String channel; // email/web/firebase
        private String templateId; // id tới nội dung
    }
}
