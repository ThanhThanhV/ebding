package com.xdp.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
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
public class EOStepDto {
    private String step;
    private String name;
    private String state;
//    @JsonFormat(shape=JsonFormat.Shape.STRING, pattern = "ddMMyyyyHHmmss")
    private Date date;
    private Long duration;
    private String history;
    private String allState;
    private String reason;
}
