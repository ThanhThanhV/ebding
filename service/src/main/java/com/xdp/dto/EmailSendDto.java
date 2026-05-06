package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class EmailSendDto {
    private List<String> tos;
    private List<String> cc;
    private String subject;
    private String body;
    private String linkPortal;
    private List<String> attachments;
}
