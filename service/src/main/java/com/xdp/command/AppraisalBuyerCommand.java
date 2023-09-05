package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.io.Serializable;
import java.util.Set;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class AppraisalBuyerCommand implements Serializable {
    private Set<String> state;
    private Set<String> vendorId;
    private Set<String> tag;
    private Set<String> sameQuestion;
}


