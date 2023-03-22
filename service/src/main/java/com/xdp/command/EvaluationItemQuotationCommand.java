package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import lombok.extern.log4j.Log4j2;

import java.io.Serializable;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class EvaluationItemQuotationCommand implements Serializable {
    private String employeeId;
    private String vendorCode;
    private String biddingCode;
    private String evaluationId;
    private String evaluationCode;
    private Long value;
    private Long key;
    private String pass;
}
