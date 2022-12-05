package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.io.Serializable;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class PRTestCommand implements Serializable {
    private String query;
    private String priority;
    private String requesterUnit;
    private String prType;
    private String requester;
}
