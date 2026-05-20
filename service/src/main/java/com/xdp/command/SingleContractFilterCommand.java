package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.time.Instant;
import java.util.List;
import java.util.Set;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class SingleContractFilterCommand implements Serializable {
    private Set<String> biddingCode;
    private String letter;
    private String biddingName;
    private String versionBidding;
    private Set<String> state;
    private Instant start;
    private Instant end;
    private String syncStatus;
}
