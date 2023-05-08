package com.xdp.ebiddinglib.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class MailContentCommand {
    private String channel;
    private String action;
    private String code;
    private String application;
}
