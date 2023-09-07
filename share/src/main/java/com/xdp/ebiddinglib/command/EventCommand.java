package com.xdp.ebiddinglib.command;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import lombok.extern.log4j.Log4j2;

import java.io.Serializable;
import java.util.List;
import java.util.Set;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class EventCommand implements Serializable {
    private String    channel;
    private String    subject;
    private String    content;
    private long      cid;
    private Set<String> to;
    private Set<String> cc;
    private Set<String> bcc;
    private Set<String> emails;
    private Set<String> cc_emails;
    private Set<String> bcc_emails;
    private List<String> attachments;

    private String args;
    private List<String> params;
    private String collapse_key;
    // private String application;
    private String event;
}
