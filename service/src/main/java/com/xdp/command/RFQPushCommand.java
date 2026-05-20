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
public class RFQPushCommand implements Serializable {
    private RFQContentPushCommand rfqContentPushCommand;
    private List<RFQItemPushCommand> rfqItemPushCommands;
}
