package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class BpLetterCriteria implements Serializable {
    private String query;
    private List<String> biddingPackageCodes;
    private List<String> states;
    private List<String> types;
//    private List<String> type;
    private String fromDate;
    private String toDate;
}
