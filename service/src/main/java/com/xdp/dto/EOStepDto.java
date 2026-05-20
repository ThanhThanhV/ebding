package com.xdp.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.extern.slf4j.Slf4j;

import java.text.SimpleDateFormat;
import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class EOStepDto {
    private String step;
    private String name;
    private String state;
//    @JsonFormat(shape=JsonFormat.Shape.STRING, pattern = "ddMMyyyyHHmmss")
    private Instant date;
    private Long duration;
    private String history;
    private String allState;
    private String reason;
}
