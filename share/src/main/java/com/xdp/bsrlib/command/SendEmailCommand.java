package com.xdp.bsrlib.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import lombok.extern.log4j.Log4j2;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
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
