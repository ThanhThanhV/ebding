package com.xdp.command;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.xdp.dto.AttachmentsDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class POHeaderCommand implements Serializable {
    private String contractType;
    private String paymentType;
    private String vendorCode;
    private Instant createDate;
    @JsonProperty("POCode")
    private String POCode ;
    @JsonProperty("ZPGORG")
    private String ZPGORG;
    private String officeCode;
    private String description;
    private String letterNumber;
    private Instant signDay;
    private String requestBy;
    private String buyer;
    private String officeRequest;
    private String incontermType;
    private String incontermVersion;
    private String location1;
    private String location2;
    private String surchargeHeader1;
    private String priceCondition1;
    private String surchargeHeader2;
    private String priceCondition2;
    private String surchargeHeader3;
    private String priceCondition3;
    private String surchargeHeader4;
    private String priceCondition4;
    private String currencyHeader;
    private String lineNumber;
    // add new PO
    private String zldb;
    private Instant znqdpdkhlcnt;
    private Instant zndkkkhd;
    private String ztotruong;
    private String zlcnt;
    private String potext;
    private String porefnum;
    private List<AttachmentsDto> attachments;
}
