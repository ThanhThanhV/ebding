package com.xdp.ebiddinglib.command;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class SendEmailCommand implements Serializable {
    private String from;
    private String fromName = "NoReply";
    @NotNull
    private Set<String> to;
    private Set<String> cc = new HashSet<String>();
    private Set<String> bcc = new HashSet<String>();
    private String subject = "TITLE";
    @NotNull
    private String content;
//    private String params;
    private Set<String> attachments = new HashSet<String>();
}
