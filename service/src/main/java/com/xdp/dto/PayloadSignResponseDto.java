package com.xdp.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.text.SimpleDateFormat;
import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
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

    private String getFromat(String strDate) {
        try {
            if (strDate == null) {
                return null;
            }
            SimpleDateFormat sdf = new SimpleDateFormat("ddMMyyyyHHmmss");
            Date d = sdf.parse(strDate);
            sdf.applyPattern("dd/MM/yyyy HH:mm:ss");
            return sdf.format(d);
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }
    public String getApprovedDate() {
        return this.getFromat(this.approvedDate);
    }

//    public String getCurrentStepDate() {
//        return this.getFromat(this.currentStepDate);
//    }
}
