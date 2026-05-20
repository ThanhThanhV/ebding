package com.xdp.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class PayloadSignResponseDto {
//    private String documentNo;
    private String type;
//    @JsonFormat(shape=JsonFormat.Shape.STRING, pattern = "ddMMyyyyHHmmss")
    private String approvedDate;
    private String symbol;
//    @JsonFormat(shape=JsonFormat.Shape.STRING, pattern = "ddMMyyyyHHmmss")
//    private String currentStepDate;
//    private String currentStepId;
//    private String currentStepName;
//    private String nextStepId;
//    private String nextStepName;
//    private String stepState;
    private String reason;
    private String status;
//    private Object[] files;

    private String getFormat(String strDate) {
        try {
            if (strDate == null) {
                return null;
            }

            DateTimeFormatter inputFormatter =
                    DateTimeFormatter.ofPattern("ddMMyyyyHHmmss");

            DateTimeFormatter outputFormatter =
                    DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

            LocalDateTime localDateTime =
                    LocalDateTime.parse(strDate, inputFormatter);

            Instant instant = localDateTime
                    .atZone(ZoneId.systemDefault())
                    .toInstant();

            return outputFormatter.withZone(ZoneId.systemDefault())
                    .format(instant);

        } catch (Exception ex) {
            log.error(ex.getMessage(), ex);
            return null;
        }
    }

    public String getApprovedDate() {
        return this.getFormat(this.approvedDate);
    }
//    public String getCurrentStepDate() {
//        return this.getFromat(this.currentStepDate);
//    }
}
