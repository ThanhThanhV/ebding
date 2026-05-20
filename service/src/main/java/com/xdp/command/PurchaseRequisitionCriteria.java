package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class PurchaseRequisitionCriteria implements Serializable {
    private String query;
    private String priority;
    private String requesterUnit;
    private String prType;
    private String requester;
    private String state;
    private Instant from;
    private Instant to;
}
