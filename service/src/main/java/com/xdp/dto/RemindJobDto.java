package com.xdp.dto;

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
public class RemindJobDto {
    private String id;
    private Number currentOrdinal;
    private Instant currentExecuteDate;
    private List<communicateChannel> communicateChannels;
    private List<timeSlot> timeSlots;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @Slf4j
    public static class timeSlot {
        private Number ordinal; // 1,2,3
        private Instant executeDate;
        private String warningType; // normal, warning,
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @Slf4j
    public static class communicateChannel {
        private String channel; // email/web/firebase
        private String templateId; // id tới nội dung
    }
}
