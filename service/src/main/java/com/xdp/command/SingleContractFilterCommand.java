package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import lombok.extern.log4j.Log4j2;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Set;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class SingleContractFilterCommand implements Serializable {
    private Set<String> biddingCode;
    private String letter;
    private String biddingName;
    private String versionBidding;
    private Set<String> state;
    private Date start;
    private Date end;
    private String syncStatus;
}
