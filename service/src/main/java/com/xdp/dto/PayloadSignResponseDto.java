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
    @JsonFormat(shape=JsonFormat.Shape.STRING, pattern = "ddMMyyyy HHmmss")
    private Date approvedDate;
    private String symbol;
    private String documentNo;
    private String type;
    private String state;
    private String reason;
    private Object[] files;

    public String getApprovedDate() {
        try {
            if (this.approvedDate == null) {
                return null;
            }
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
            return sdf.format(this.approvedDate);
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }
}
