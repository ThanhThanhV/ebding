package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class CheckListCompleteCommand {
    private String biddingPackageCode;
    @NotNull
    private String refType; // Document
    @NotNull
    private String refId; // DocumentId
    @NotNull
    private String state; // DocumentId
}
